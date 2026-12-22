package com.mini.biz.manager.sale;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.RedisConstant;
import com.mini.common.enums.str.OrderStatus;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.common.utils.wx.WxPayService;
import com.mini.common.utils.wx.model.Amount;
import com.mini.common.utils.wx.model.WxRefundApplyDTO;
import com.mini.core.config.PaymentAppender;
import com.mini.manager.service.BmOrderService;
import com.mini.pojo.mapper.sale.BmOrderStructMapper;
import com.mini.pojo.model.dto.sale.BmOrderDTO;
import com.mini.pojo.model.edit.sale.BmOrderEdit;
import com.mini.pojo.model.query.sale.BmOrderQuery;
import com.mini.pojo.model.request.sale.BmOrderRefundRequest;
import com.mini.pojo.model.request.sale.BmOrderRequest;
import com.mini.pojo.model.vo.sale.BmOrderVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author zhl
 * @create 2024/12/3 17:40
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmOrderBiz {

    private final BmOrderService bmOrderService;

    private final WxPayService wxPayService;

    private static final Logger paylogger = LoggerFactory.getLogger(PaymentAppender.class);

    /**
     * 分页
     */
    public IPage<BmOrderVo> page(BmOrderQuery query) {
        IPage<BmOrderDTO> page = bmOrderService.page(query);
        return page.convert(BmOrderStructMapper.INSTANCE::dto2Vo);
    }

    /**
     * 获取当条订单详情
     */
    public BmOrderVo getEntityById(Long id) {
        BmOrderDTO bmOrderDTO = bmOrderService.selectById(id);
        return BmOrderStructMapper.INSTANCE.dto2Vo(bmOrderDTO);
    }

    /**
     * 新增订单信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void insert(BmOrderRequest request) {
        bmOrderService.add(BmOrderStructMapper.INSTANCE.req2Dto(request));
    }

    /**
     * 删除单条信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void del(long id) {
        bmOrderService.del(id);
    }

    /**
     * 修改信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(BmOrderEdit edit) {
        bmOrderService.update(BmOrderStructMapper.INSTANCE.edit2Dto(edit));
    }

    /**
     * 普通订单退款-针对小程序订单
     */
    @Transactional(rollbackFor = Exception.class)
    public void simpleRefund(@Valid BmOrderRefundRequest request) {
        String redisKey = RedisConstant.ORDER_REFUND_APPLY_KEY + request.getPayNo();
        // 退款申请id
        Long resApply = RedisUtils.getCacheObject(redisKey);

        // 1.当前支付订单，存在未成功退款申请
        if (Objects.nonNull(resApply)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前支付订单，存在未成功退款申请");
        }

        // 2.校验当前订单是否存在，且满足退款要求
        BmOrderDTO bmOrderDTO = bmOrderService.selectById(request.getId());
        if (Objects.isNull(bmOrderDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "订单不存在");
        }

        if (!OrderStatus.HAVE_PAID.equals(bmOrderDTO.getOrderStatus()) &&
                !OrderStatus.CONSUME_PAID.equals(bmOrderDTO.getOrderStatus())) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "订单状态异常,不支持退款");
        }

        // 365天前的订单不可退款
        if (bmOrderDTO.getOrderCreateTime().isBefore(LocalDateTime.now().minusDays(365))) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "订单创建时间超出365天，不支持退款");
        }

        // 3.进行历史订单退款查询，判断当前金额是否超过支付总金额
        List<BmOrderDTO> bmOrderDTOList = bmOrderService.selectListByPayNoRefund(request.getPayNo());
        if (CollectionUtils.isNotEmpty(bmOrderDTOList)) {
            Long refundPrice = bmOrderDTOList.stream().mapToLong(BmOrderDTO::getOrderActualPrice).sum();

            // 加上当前预退款金额
            refundPrice += request.getRefundPrice();

            // 如果退款金额大于支付金额，抛出异常
            if (refundPrice > bmOrderDTO.getOrderActualPrice()) {
                throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "退款金额超出支付金额，不允许退款");
            }
        }

        // 退款单号
        long refundId = IDGenerator.next();

        // 4.发送微信退款申请
        WxRefundApplyDTO wxRefundApplyDTO = getWxRefundApplyDTO(request, bmOrderDTO, refundId);
        wxPayService.refund(wxRefundApplyDTO);

        // 5.插入退款申请记录
        BmOrderDTO refundDTO = new BmOrderDTO();
        BeanUtils.copyProperties(bmOrderDTO, refundDTO);
        refundDTO.setId(refundId);
        refundDTO.setPayTime(null);
        refundDTO.setOrderActualPrice(null);
        refundDTO.setOrderCreateTime(LocalDateTime.now());
        refundDTO.setOrderStatus(OrderStatus.REFUND_APPLY);
        bmOrderService.add(refundDTO);

        // 6.redis插入退款申请，等待定时任务，定时刷新
        RedisUtils.setCacheObject(redisKey, refundDTO.getId());

        paylogger.info("归属手机号：【{}】；微信退款申请，订单号：{}，退款单号：{}", bmOrderDTO.getOrderPhone(), bmOrderDTO.getPayNo(), refundId);
    }

    /**
     * 获取微信退款申请参数
     */
    @NotNull
    private static WxRefundApplyDTO getWxRefundApplyDTO(BmOrderRefundRequest request, BmOrderDTO bmOrderDTO, long refundId) {
        WxRefundApplyDTO wxRefundApplyDTO = new WxRefundApplyDTO();
        wxRefundApplyDTO.setOut_trade_no(String.valueOf(bmOrderDTO.getId()));
        wxRefundApplyDTO.setOut_refund_no(String.valueOf(refundId));
        wxRefundApplyDTO.setReason("客户与商家沟通，申请退款");
        Amount amount = new Amount();
        Integer refundPrice = request.getRefundPrice();
        amount.setRefund(refundPrice / 100);  // 系统内存的是10000，此处/100必定整除
        amount.setTotal(bmOrderDTO.getOrderActualPrice() / 100);
        amount.setCurrency("CNY");
        wxRefundApplyDTO.setAmount(amount);
        return wxRefundApplyDTO;
    }
}
