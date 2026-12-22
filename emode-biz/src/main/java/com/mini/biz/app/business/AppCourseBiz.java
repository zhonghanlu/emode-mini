package com.mini.biz.app.business;

import com.baomidou.lock.LockInfo;
import com.baomidou.lock.LockTemplate;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mini.app.service.BmWxService;
import com.mini.common.config.properties.SmsProperties;
import com.mini.common.config.properties.WxProperties;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.RedisConstant;
import com.mini.common.enums.str.*;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.queue.RedisDelayedQueue;
import com.mini.common.utils.DecimalUtil;
import com.mini.common.utils.LoginUtils;
import com.mini.common.utils.http.ServletUtil;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.common.utils.sms.SmsUtil;
import com.mini.common.utils.thread.ThreadPoolUtils;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.common.utils.wx.WxPayService;
import com.mini.common.utils.wx.model.*;
import com.mini.core.config.PaymentAppender;
import com.mini.manager.service.*;
import com.mini.pojo.mapper.operate.BmPosterStructMapper;
import com.mini.pojo.mapper.sale.BmProductStructMapper;
import com.mini.pojo.model.dto.operate.BmPosterDTO;
import com.mini.pojo.model.dto.operate.BmPullNewDTO;
import com.mini.pojo.model.dto.org.BmPatriarchDTO;
import com.mini.pojo.model.dto.sale.BmOrderDTO;
import com.mini.pojo.model.dto.sale.BmOrderItemDTO;
import com.mini.pojo.model.dto.sale.BmProductAppDTO;
import com.mini.pojo.model.dto.sale.BmProductDTO;
import com.mini.pojo.model.dto.wx.BmWxDTO;
import com.mini.pojo.model.query.sale.BmProductAppQuery;
import com.mini.pojo.model.request.wx.BmWxPayQueryRequest;
import com.mini.pojo.model.request.wx.BmWxPayQueryResponse;
import com.mini.pojo.model.request.wx.BmWxPrePayRequest;
import com.mini.pojo.model.request.wx.BmWxPrePayResponse;
import com.mini.pojo.model.vo.business.BmWxOrderDetailVo;
import com.mini.pojo.model.vo.operate.BmPosterVo;
import com.mini.pojo.model.vo.sale.BmProductAppDetailVo;
import com.mini.pojo.model.vo.sale.BmProductAppVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author zhl
 * @create 2025/3/18 16:05
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AppCourseBiz {

    private final BmPosterService bmPosterService;

    private final BmProductService bmProductService;

    private final WxPayService wxPayService;

    private final WxProperties wxProperties;

    private final BmOrderService bmOrderService;

    private final BmOrderItemService bmOrderItemService;

    private final BmWxService bmWxService;

    private final BmPatriarchService bmPatriarchService;

    private final BmPullNewService bmPullNewService;

    private final SmsUtil smsUtil;

    private final SmsProperties smsProperties;

    private final LockTemplate lockTemplate;

    private final RedisDelayedQueue redisDelayedQueue;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String WX_PAY_SENSE = "WECHATPAY/SIGNTEST/";

    private static final String SUCCESS = "SUCCESS";

    private static final Logger paylogger = LoggerFactory.getLogger(PaymentAppender.class);

    /**
     * 课程页轮播图 与主页轮播图 汇成一个通用接口
     */
    public List<BmPosterVo> coursePoster() {
        List<BmPosterDTO> bmPosterDTOList = bmPosterService.getDefaultPoster(PosterType.MINI_COURSE_PAGE, 4);
        return BmPosterStructMapper.INSTANCE.dtoList2VoList(bmPosterDTOList);
    }

    /**
     * 课程页查询课程信息
     */
    public IPage<BmProductAppVo> courseInfo(BmProductAppQuery query) {
        IPage<BmProductAppDTO> bmProductAppDTOPage = bmProductService.pageForApp(query);
        return bmProductAppDTOPage.convert(BmProductStructMapper.INSTANCE::appDto2Vo);
    }

    /**
     * 课程详细信息
     */
    public BmProductAppDetailVo productAppDetailVo(Long productId) {
        BmProductDTO bmProductDTO = bmProductService.selectById(productId);
        return BmProductStructMapper.INSTANCE.appDto2DetailVo(bmProductDTO);
    }

    /**
     * 课程购买预览详情
     */
    public BmWxOrderDetailVo wxOrderDetail(Long productId) {
        // 获取家长手机号
        Long patriarchId = LoginUtils.getLoginUser().getPatriarchId();
        BmProductDTO bmProductDTO = bmProductService.selectById(productId);
        BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectById(patriarchId);
        // 校验基础信息
        verifyBaseInfo(bmPatriarchDTO, bmProductDTO);

        // 获取拉新价格 仅体系课可使用拉新金额
        Integer drainagePrice = ProductType.LONG.equals(bmProductDTO.getProductType()) ? bmPatriarchDTO.getPullAmount() : 0;

        // 订单实际价格
        int actualPrice = DecimalUtil.sub(bmProductDTO.getProductReducedPrice(), drainagePrice);
        if (actualPrice <= 0) {
            drainagePrice = bmProductDTO.getProductReducedPrice();
            // 默认支付一分
            actualPrice = 100;
        }

        return BmWxOrderDetailVo.builder()
                .sourcePrice(bmProductDTO.getProductPrice())  // 原价
                .reducedPrice(bmProductDTO.getProductReducedPrice()) // 优惠后价 划线价
                .drainagePrice(drainagePrice) // 拉新优惠金额
                .actualPrice(actualPrice) // 实际支付价格
                .build();
    }

    /**
     * 课程支付
     * JSAPI/小程序 下单业务
     *
     * @return prepay_id 微信返回的prepay_id
     */
    @Transactional(rollbackFor = Exception.class)
    public BmWxPrePayResponse wxPrePay(BmWxPrePayRequest request) {
        // 获取家长手机号
        String phoneNumber = LoginUtils.getLoginUser().getPhoneNumber();
        Long patriarchId = LoginUtils.getLoginUser().getPatriarchId();

        LockInfo lockInfo = lockTemplate.lock(RedisConstant.ORDER_PRE_PAY_LOCK + phoneNumber, 30000L, 5000L);
        if (Objects.isNull(lockInfo)) {
            paylogger.warn("手机号：【{}】 预支付正在处理中", phoneNumber);
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "订单创建中，请稍后");
        }

        BmWxPrePayResponse payResponse;
        try {
            BmProductDTO bmProductDTO = bmProductService.selectById(request.getProductId());

            BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectById(patriarchId);
            // 校验基础信息
            verifyBaseInfo(bmPatriarchDTO, bmProductDTO);

            // 获取拉新价格 仅体系课可使用拉新金额
            Integer drainagePrice = ProductType.LONG.equals(bmProductDTO.getProductType()) ? bmPatriarchDTO.getPullAmount() : 0;

            // 订单实际价格
            int actualPrice = DecimalUtil.sub(bmProductDTO.getProductReducedPrice(), drainagePrice);
            if (actualPrice <= 0) {
                drainagePrice = bmProductDTO.getProductReducedPrice();
                // 默认支付一分
                actualPrice = 100;
            }

            // 创建订单
            BmOrderDTO bmOrderDTO = getBmOrderDTO(bmProductDTO, phoneNumber, actualPrice, drainagePrice);

            // 修改用户拉新金额
            bmPatriarchDTO.setPullAmount(bmPatriarchDTO.getPullAmount() - drainagePrice);
            bmPatriarchService.update(bmPatriarchDTO);

            // 封装微信预下单
            BmWxDTO bmWxDTO = bmWxService.selectByPhoneNumber(phoneNumber);
            WxPayDTO wxPayDTO = getWxPayDTO(bmOrderDTO, bmWxDTO);
            String prepayId = wxPayService.getPrepayId(wxPayDTO);

            // 更新预支付id
            bmOrderDTO.setPrepayId(prepayId);
            bmOrderService.add(bmOrderDTO);

            Map<String, String> paySignMap = wxPayService.getPaySignMap(WxSignaturePayType.MINI, prepayId);
            paylogger.info("归属手机号：【{}】；微信支付回调prepayId:{},回执签名map：{}", phoneNumber, prepayId, paySignMap);

            // 加入延迟队列，此处使用redis过期策略模拟，十五分钟过期，集群情况禁止使用
            redisDelayedQueue.addQueueSeconds(bmOrderDTO.getId(), 900, OrderPayExpirationListener.class);
            RedisUtils.setCacheObject(RedisConstant.ORDER_EXPIRE_KEY + bmOrderDTO.getId(), prepayId, Duration.ofSeconds(900));

            payResponse = BmWxPrePayResponse
                    .builder()
                    .orderId(bmOrderDTO.getId())
                    .prepayId(prepayId)
                    .sourcePrice(bmProductDTO.getProductPrice())  // 原价
                    .reducedPrice(bmProductDTO.getProductReducedPrice()) // 优惠后价 划线价
                    .drainagePrice(drainagePrice) // 拉新优惠金额
                    .actualPrice(actualPrice) // 实际支付价格
                    .expireTime(900)
                    .paySignMap(paySignMap)
                    .build();
        } finally {
            lockTemplate.releaseLock(lockInfo);
        }
        paylogger.info("归属手机号：【{}】；页面回显数据：{}", phoneNumber, payResponse);
        return payResponse;
    }

    /**
     * 订单信息校验
     */
    private static void verifyBaseInfo(BmPatriarchDTO bmPatriarchDTO, BmProductDTO bmProductDTO) {
        if (Objects.isNull(bmPatriarchDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前家长信息不存在");
        }

        // 商品信息校验
        verifyProductInfo(bmProductDTO);
    }

    /**
     * 商品信息校验
     */
    private static void verifyProductInfo(BmProductDTO bmProductDTO) {
        if (Objects.isNull(bmProductDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前商品信息不存在");
        }

        if (ProductStatus.STOP.equals(bmProductDTO.getStatus()) ||
                ProductShowStatus.DELIST.equals(bmProductDTO.getShowStatus())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前商品状态信息不在可售范围内");
        }
    }

    /**
     * 本系统订单生成
     */
    private BmOrderDTO getBmOrderDTO(BmProductDTO bmProductDTO, String phoneNumber, int actualPrice, int drainagePrice) {
        BmOrderDTO bmOrderDTO = new BmOrderDTO();
        bmOrderDTO.setId(IDGenerator.next());
        bmOrderDTO.setOrderCreateTime(LocalDateTime.now());
        bmOrderDTO.setOrderPrice(actualPrice);
        bmOrderDTO.setOrderReducedPrice(drainagePrice); // 拉新优惠金额
        bmOrderDTO.setOrderProductName(bmProductDTO.getProductName());
        bmOrderDTO.setOrderStatus(OrderStatus.TO_PAID);
        bmOrderDTO.setOrderPhone(phoneNumber);

        // 关联详细信息
        BmOrderItemDTO bmOrderItemDTO = new BmOrderItemDTO();
        bmOrderItemDTO.setId(IDGenerator.next());
        bmOrderItemDTO.setOrderId(bmOrderDTO.getId());
        bmOrderItemDTO.setProductId(bmProductDTO.getId());
        bmOrderItemDTO.setProductTitle(bmProductDTO.getProductName());

        bmOrderItemService.saveBatch(Collections.singletonList(bmOrderItemDTO));
        return bmOrderDTO;
    }

    /**
     * 微信预下单
     */
    private WxPayDTO getWxPayDTO(BmOrderDTO bmOrderDTO, BmWxDTO bmWxDTO) {
        WxPayDTO wxPayDTO = new WxPayDTO();
        wxPayDTO.setAppid(wxProperties.getAppId());
        wxPayDTO.setMchid(wxProperties.getMchId());
        wxPayDTO.setDescription(bmOrderDTO.getOrderProductName());
        wxPayDTO.setOutTradeNo(String.valueOf(bmOrderDTO.getId()));
        wxPayDTO.setNotifyUrl(wxProperties.getNotifyUrl());
        wxPayDTO.setAmount(new Amount(bmOrderDTO.getOrderPrice() / 100, "CNY")); //必定整除
        wxPayDTO.setPayer(new Payer(bmWxDTO.getOpenId())); // SparksFly
        return wxPayDTO;
    }

    /**
     * 课程支付
     * JSAPI/小程序 回调业务
     */
    @Transactional(rollbackFor = Exception.class)
    public String wxPayNotify(String serial,
                              String signature,
                              String timestamp,
                              String nonce,
                              HttpServletRequest request,
                              HttpServletResponse response) throws JsonProcessingException {
        // 获取加密报文
        String requestBody = ServletUtil.getRequestBody(request);

        paylogger.debug("微信支付回调serial:{},回执签名:{},回执时间:{},回执nonce:{}", serial, signature, timestamp, nonce);
        paylogger.debug("微信支付回调报文requestBody:{}", requestBody);

        // 处理 探测流量
        if (signature.startsWith(WX_PAY_SENSE)) {
            response.setStatus(400);
            return objectMapper.writeValueAsString(buildResultMap(WxPayStatus.FAIL));
        }
        // 1.验签
        boolean verify = wxPayService.verify(timestamp, nonce, requestBody, signature);

        // 验签失败
        if (!verify) {
            response.setStatus(400);
            paylogger.error("微信回调信息验签失败");
            return objectMapper.writeValueAsString(buildResultMap(WxPayStatus.FAIL));
        }

        // 2.对回调通知内容进行解密
        WxPayBackRequest wxPayBackRequest = objectMapper.readValue(requestBody, WxPayBackRequest.class);
        paylogger.info("报文数据json转换:{}", wxPayBackRequest);
        WxPayBackDTO wxPayBackDTO = wxPayService.decryptBackInfo(wxPayBackRequest.getResource());

        if (Objects.isNull(wxPayBackDTO)) {
            paylogger.error("微信回调信息解密失败");
            return objectMapper.writeValueAsString(buildResultMap(WxPayStatus.FAIL));
        }

        // 处理业务 处理扣除拉新金额
        handlerPaySuccess(wxPayBackDTO);

        // 响应
        response.setStatus(200);
        return objectMapper.writeValueAsString(buildResultMap(WxPayStatus.SUCCESS));
    }

    /**
     * 课程支付
     * JSAPI/小程序 查单业务
     */
    @Transactional(rollbackFor = Exception.class)
    public BmWxPayQueryResponse wxPayQuery(BmWxPayQueryRequest request) {
        Long orderId = request.getOrderId();

        BmOrderDTO bmOrderDTO = bmOrderService.selectById(orderId);

        if (Objects.isNull(bmOrderDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前订单数据有误");
        }

        // 如果订单已经在回调中处理，直接返回，不进行再次查询
        if (OrderStatus.HAVE_PAID.equals(bmOrderDTO.getOrderStatus())) {
            return BmWxPayQueryResponse.builder()
                    .orderId(orderId)
                    .orderStatus(OrderStatus.HAVE_PAID)
                    .build();
        }

        // 查询
        WxPayBackDTO wxPayBackDTO = wxPayService.queryPayStatus(orderId);

        if (SUCCESS.equals(wxPayBackDTO.getTrade_state())) {
            // 处理订单状态
            handlerPaySuccess(wxPayBackDTO);
            // 返回成功状态
            return BmWxPayQueryResponse.builder()
                    .orderId(orderId)
                    .orderStatus(OrderStatus.HAVE_PAID)
                    .build();
        }

        return BmWxPayQueryResponse.builder()
                .orderId(orderId)
                .orderStatus(OrderStatus.TO_PAID)
                .build();
    }

    /**
     * 处理微信支付回调业务
     */
    private void handlerPaySuccess(WxPayBackDTO wxPayBackDTO) {
        // 1.获取订单ID
        Long orderId = Long.parseLong(wxPayBackDTO.getOut_trade_no());

        // 2.先获取分布式锁，避免并发重复处理
        LockInfo lockInfo = lockTemplate.lock(RedisConstant.ORDER_PAY_LOCK + orderId, 30000L, 5000L);
        if (Objects.isNull(lockInfo)) {
            paylogger.warn("订单【{}】正在处理中，本次回调跳过", orderId);
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前订单正在处理中");
        }

        BmOrderDTO bmOrderDTO = null;
        try {
            // 3.在锁内重新查询订单，确保数据最新
            bmOrderDTO = bmOrderService.selectById(orderId);
            if (Objects.isNull(bmOrderDTO)) {
                paylogger.error("订单【{}】不存在", orderId);
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前订单数据有误");
            }

            // 4.校验订单状态（幂等性检查）
            if (!OrderStatus.TO_PAID.equals(bmOrderDTO.getOrderStatus())) {
                paylogger.warn("订单【{}】状态为【{}】，已处理过，本次回调跳过", orderId, bmOrderDTO.getOrderStatus());
                return;
            }

            // 5.校验微信支付状态
            if (!SUCCESS.equals(wxPayBackDTO.getTrade_state())) {
                paylogger.error("订单【{}】微信支付状态异常：{}", orderId, wxPayBackDTO.getTrade_state_desc());
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前订单状态有误" + wxPayBackDTO.getTrade_state_desc());
            }

            // 6.处理订单支付成功逻辑
            bmOrderDTO.setConsumeNo("HX" + IDGenerator.next());
            bmOrderDTO.setOrderStatus(OrderStatus.HAVE_PAID);
            bmOrderDTO.setPayNo(wxPayBackDTO.getTransaction_id());
            bmOrderDTO.setPayTime(wxPayBackDTO.getSuccess_time());

            // 微信返回的payer_total是分为单位，系统存储是10000=1元，需要转换：微信金额(分)*100=系统金额
            Integer payerTotal = wxPayBackDTO.getAmount().getPayer_total();
            if (Objects.isNull(payerTotal) || payerTotal <= 0) {
                paylogger.error("归属手机号：【{}】；微信支付回调金额异常，订单编号:{}, payer_total:{}",
                        bmOrderDTO.getOrderPhone(), wxPayBackDTO.getOut_trade_no(), payerTotal);
                return;
            }

            // 微信金额(分) * 100 = 系统金额(10000=1元)
            Integer systemAmount = payerTotal * 100;
            bmOrderDTO.setOrderActualPrice(systemAmount);
            bmOrderService.update(bmOrderDTO);

            paylogger.info("归属手机号：【{}】；微信支付回调业务成功，订单编号:{}", bmOrderDTO.getOrderPhone(), wxPayBackDTO.getOut_trade_no());
            paylogger.info("归属手机号：【{}】；微信返回金额(分):{}, 系统存储金额(10000=1元):{}",
                    bmOrderDTO.getOrderPhone(), payerTotal, systemAmount);
        } finally {
            // 释放
            lockTemplate.releaseLock(lockInfo);
        }

        // 7.处理拉新金额 仅支付体系课程 才会赠送拉新金额
        BmProductDTO productDTO = bmOrderItemService.getProductDTO(orderId);
        if (ProductType.LONG.equals(productDTO.getProductType())) {
            ThreadPoolUtils.execute(() -> handlerPullAmountById(orderId));
        }

        // 短信通知
        ThreadPoolUtils.execute(() -> handlerSmsBuyById(orderId));
    }

    /**
     * 短信通知（根据订单ID）
     */
    private void handlerSmsBuyById(Long orderId) {
        BmOrderDTO bmOrderDTO = bmOrderService.selectById(orderId);
        if (bmOrderDTO == null) {
            return;
        }
        String orderPhone = bmOrderDTO.getOrderPhone();
        BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectByPhone(orderPhone);
        BmProductDTO productDTO = bmOrderItemService.getProductDTO(bmOrderDTO.getId());

        // 尊敬的${patriarchName}，您购买的${curType}课程，请及时为孩子核销，可在“启智编梦”小程序我的订单中进行核销处理。
        Map<String, String> templateParam = new HashMap<>();
        templateParam.put("patriarchName", bmPatriarchDTO.getPatName().replace(" ", ""));
        templateParam.put("curType", productDTO.getCourseType().getStringValue());
        smsUtil.sendSms(orderPhone, smsProperties.getSignName(), smsProperties.getTemplateCodeBuy(), templateParam);
    }

    /**
     * 处理拉新金额（根据订单ID）
     */
    private void handlerPullAmountById(Long orderId) {
        BmOrderDTO bmOrderDTO = bmOrderService.selectById(orderId);
        if (bmOrderDTO == null) {
            return;
        }
        // 订单金额 目前仅有一个商品
        BmProductDTO productDTO = bmOrderItemService.getProductDTO(bmOrderDTO.getId());

        // 扣除拉新金额
        String orderPhone = bmOrderDTO.getOrderPhone();
        BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectByPhone(orderPhone);
        // 新增对方拉新金额
        BmPullNewDTO bmPullNewDTO = bmPullNewService.selectByNewId(bmPatriarchDTO.getId());
        if (Objects.nonNull(bmPullNewDTO)) {
            bmPullNewDTO.setReward(bmPullNewDTO.getReward() + 1000000); // 100
            bmPullNewDTO.setReason(bmPatriarchDTO.getPatName() + " 商品购买：" + productDTO.getProductName());
            bmPullNewService.update(bmPullNewDTO);
            // 更新对方总金额
            BmPatriarchDTO patriarchDTO = bmPatriarchService.selectById(bmPullNewDTO.getSourcePatriarchId());
            patriarchDTO.setPullAmount(patriarchDTO.getPullAmount() + 1000000); // 100
            bmPatriarchService.update(patriarchDTO);
        }
    }

    /**
     * 构建微信支付响应
     */
    private Map<String, String> buildResultMap(WxPayStatus wxPayStatus) {
        Map<String, String> resultMap = new HashMap<>();
        switch (wxPayStatus) {
            case SUCCESS:
                resultMap.put("code", "200");
                break;
            case FAIL:
                resultMap.put("code", "FAIL");
                resultMap.put("message", "失败");
                break;
            default:
                resultMap.put("code", "FAIL");
        }
        return resultMap;
    }
}
