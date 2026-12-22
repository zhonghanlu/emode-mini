package com.mini.web.schedule;

import com.baomidou.lock.LockInfo;
import com.baomidou.lock.LockTemplate;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mini.common.config.properties.SmsProperties;
import com.mini.common.constant.RedisConstant;
import com.mini.common.constant.StuClassHourConstant;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.HandlerClassStatus;
import com.mini.common.enums.str.OrderStatus;
import com.mini.common.enums.str.ProductType;
import com.mini.common.utils.DecimalUtil;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.common.utils.sms.SmsUtil;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.common.utils.wx.WxPayService;
import com.mini.common.utils.wx.model.WxPayRefundQueryDTO;
import com.mini.core.config.PaymentAppender;
import com.mini.manager.service.*;
import com.mini.pojo.entity.course.BmHandlerClass;
import com.mini.pojo.entity.sale.BmOrder;
import com.mini.pojo.entity.sale.BmOrderRefund;
import com.mini.pojo.mapper.sale.BmOrderStructMapper;
import com.mini.pojo.model.dto.operate.BmPullNewDTO;
import com.mini.pojo.model.dto.org.BmPatriarchDTO;
import com.mini.pojo.model.dto.org.BmStuConsumeClassHourDTO;
import com.mini.pojo.model.dto.org.BmStudentDTO;
import com.mini.pojo.model.dto.sale.BmOrderDTO;
import com.mini.pojo.model.dto.sale.BmProductDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;

/**
 * @author zhl
 * @create 2025/8/7 15:29
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmWxRefundQuerySchedule {

    private final BmOrderService bmOrderService;

    private final WxPayService wxPayService;

    private final BmOrderRefundService bmOrderRefundService;

    private final BmHandlerClassService bmHandlerClassService;

    private final BmStuClassHourService bmStuClassHourService;

    private final BmOrderItemService bmOrderItemService;

    private final BmHandlerClassOrderRelationService bmHandlerClassOrderRelationService;

    private final BmStuConsumeClassHourService bmStuConsumeClassHourService;

    private final BmStudentService bmStudentService;

    private final BmPullNewService bmPullNewService;

    private final BmPatriarchService bmPatriarchService;

    private final SmsUtil smsUtil;

    private final SmsProperties smsProperties;

    private final LockTemplate lockTemplate;

    private static final String REFUND_SUCCESS = "SUCCESS";

    private static final Logger paylogger = LoggerFactory.getLogger(PaymentAppender.class);

    /**
     * 30 秒检查一次退款状态
     * 事务处理需优化
     */
    @Transactional(rollbackFor = Exception.class)
    @Scheduled(cron = "0/30 * * * * ?")
    public void refundQuery() {
        Collection<String> refundKeys = RedisUtils.keys(RedisConstant.ORDER_REFUND_APPLY_KEY + "*");

        // 不存在退款订单，直接返回
        if (CollectionUtils.isEmpty(refundKeys)) {
            return;
        }

        // 存在待处理的退款订单
        refundKeys.forEach(key -> {
            Long refundId = RedisUtils.getCacheObject(key);
            // 根据订单号进行上锁，保证同时仅有一条线程处理
            String redisLockKey = RedisConstant.ORDER_REFUND_KEY + refundId;
            LockInfo lockInfo = lockTemplate.lock(redisLockKey, 30000L, 5000L);

            // 获取锁失败，直接返回
            if (Objects.isNull(lockInfo)) {
                return;
            }

            try {
                // 退款订单信息
                BmOrderDTO bmOrderDTO = checkOrderInfo(key, refundId);
                if (bmOrderDTO == null) return;

                // 查询订单退款数据
                WxPayRefundQueryDTO wxPayRefundQueryDTO = wxPayService.refundQuery(String.valueOf(refundId));

                // 更新退款订单数据
                bmOrderDTO.setPayTime(wxPayRefundQueryDTO.getSuccess_time());
                bmOrderDTO.setOrderActualPrice(-wxPayRefundQueryDTO.getAmount().getRefund() * 100); // 塞入负数表示退款金额

                // 保存退款详细记录信息
                Long refundInfoId = saveRefundInfo(refundId, wxPayRefundQueryDTO);

                // 获取原订单
                String payNo = key.substring(RedisConstant.ORDER_REFUND_APPLY_KEY.length());
                BmOrder order = bmOrderService.getOrderIdByPayNo(payNo);

                if (REFUND_SUCCESS.equals(wxPayRefundQueryDTO.getStatus())) {
                    // 处理当前订单相关联的业务数据
                    handlerNoHandlerClassData(order, refundInfoId, order.getOrderConsumedId());

                    // 处理拉新金额
                    handlerPullAmountById(order.getId(), order.getOrderPhone());

                    // 发送退款成功消息通知
                    Map<String, String> params = new HashMap<>();
                    double refundPrice = DecimalUtil.div(wxPayRefundQueryDTO.getAmount().getRefund(), 100);
                    params.put("refundPrice", String.valueOf(refundPrice));
                    smsUtil.sendSms(bmOrderDTO.getOrderPhone(), smsProperties.getSignName(), smsProperties.getTemplateCodeRefund(), params);

                    order.setOrderStatus(OrderStatus.REFUNDED);
                    bmOrderDTO.setOrderStatus(OrderStatus.REFUNDED);
                } else {
                    // 退款失败处理
                    order.setOrderStatus(OrderStatus.REFUND_FAIL);
                    bmOrderDTO.setOrderStatus(OrderStatus.REFUND_FAIL);
                }

                // 更新订单状态
                bmOrderService.update(BmOrderStructMapper.INSTANCE.entity2Dto(order)); // 原订单
                bmOrderService.update(bmOrderDTO); // 退款订单

                // 删除缓存
                RedisUtils.deleteObject(key);

                paylogger.info("归属手机号：【{}】；订单退款成功，订单号：{}", bmOrderDTO.getOrderPhone(), refundId);
            } finally {
                lockTemplate.releaseLock(lockInfo);
            }
        });
    }

    /**
     * 处理拉新金额
     *
     * @param orderPhone 订单手机号
     */
    private void handlerPullAmountById(Long orderId, String orderPhone) {
        // 判断当前商品是否符合为拉新商品
        BmProductDTO productDTO = bmOrderItemService.getProductDTO(orderId);
        if (!ProductType.LONG.equals(productDTO.getProductType())) {
            return;
        }

        // 查询当前手机号，是否有人拉新
        BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectByPhone(orderPhone);
        BmPullNewDTO bmPullNewDTO = bmPullNewService.selectByNewId(bmPatriarchDTO.getId());

        // 不存在拉新人，直接返回
        if (Objects.isNull(bmPullNewDTO)) {
            return;
        }

        // 扣除
        bmPullNewDTO.setReward(bmPullNewDTO.getReward() - 1000000); // 100
        bmPullNewService.update(bmPullNewDTO);
        // 更新对方总金额
        BmPatriarchDTO patriarchDTO = bmPatriarchService.selectById(bmPullNewDTO.getSourcePatriarchId());
        if (Objects.nonNull(patriarchDTO)) {
            int res = patriarchDTO.getPullAmount() - 1000000;
            res = Math.max(res, 0);
            patriarchDTO.setPullAmount(res); // 最低为0
            bmPatriarchService.update(patriarchDTO);
        }
    }

    /**
     * 处理原订单数据
     * 1.未核销
     * 2.已核销
     * 2.1.未分班
     * 2.2.已分班
     *
     * @param bmOrder      订单
     * @param refundInfoId 退款记录id
     */
    private void handlerNoHandlerClassData(BmOrder bmOrder, Long refundInfoId, Long stuId) {
        BmHandlerClass bmHandlerClass = bmHandlerClassOrderRelationService.selectHandlerClassOrder(bmOrder.getId());
        // 未核销
        if (Objects.isNull(bmHandlerClass)) {
            // 没有待分班信息，且当前订单已经分配了，直接扣减课时
            if (Objects.nonNull(stuId)) {
                deductClassHour(bmOrder, stuId);
            }
            return;
        }

        // 已经核销，未分班
        if (HandlerClassStatus.TO_HANDLER_CLASS.equals(bmHandlerClass.getHandlerClassStatus())) {
            bmHandlerClass.setDelFlag(Delete.YES);
            bmHandlerClassService.updateById(bmHandlerClass);
        }

        // 已经核销，已分班
        if (HandlerClassStatus.HANDLER_CLASS_ED.equals(bmHandlerClass.getHandlerClassStatus())) {
            log.warn("订单已核销，已分班");
            LambdaUpdateWrapper<BmOrderRefund> wrapper = Wrappers.lambdaUpdate(BmOrderRefund.class);
            wrapper.eq(BmOrderRefund::getId, refundInfoId)
                    .set(BmOrderRefund::getRemark, "订单已核销，已分班");
            bmOrderRefundService.update(wrapper);
        }

        // 扣除课时
        // TODO:会存在 课时 无法精确扣除的情况；全量扣除
        deductClassHour(bmOrder, stuId);
    }

    /**
     * 扣除课时
     *
     * @param bmOrder 订单
     * @param stuId   学生id
     */
    private void deductClassHour(BmOrder bmOrder, Long stuId) {
        BmProductDTO productDTO = bmOrderItemService.getProductDTO(bmOrder.getId());
        if (Objects.nonNull(productDTO)) {
            bmStuClassHourService.handlerStuClassHour(stuId, productDTO.getCourseType(),
                    StuClassHourConstant.SUBTRACT, productDTO.getProductHour(), bmOrder.getOrderPhone());

            // 记录课时消耗
            BmStudentDTO bmStudentDTO = bmStudentService.selectById(stuId);
            BmStuConsumeClassHourDTO bmStuConsumeClassHourDTO = new BmStuConsumeClassHourDTO();
            bmStuConsumeClassHourDTO.setId(IDGenerator.next());
            bmStuConsumeClassHourDTO.setStuId(stuId);
            bmStuConsumeClassHourDTO.setStuName(bmStudentDTO.getStuName());
            bmStuConsumeClassHourDTO.setConsumeClassHour(Long.valueOf(productDTO.getProductHour()));
            bmStuConsumeClassHourDTO.setClassHourType(productDTO.getCourseType());
            bmStuConsumeClassHourDTO.setCurId(0L);
            bmStuConsumeClassHourDTO.setCurName("退款扣除");
            bmStuConsumeClassHourService.batchSave(Collections.singletonList(bmStuConsumeClassHourDTO));
        }
    }

    /**
     * 检查订单信息
     *
     * @param key      缓存key
     * @param refundId 退款订单id
     * @return 订单信息
     */
    @Nullable
    private BmOrderDTO checkOrderInfo(String key, Long refundId) {
        BmOrderDTO bmOrderDTO = bmOrderService.selectById(refundId);

        // 订单不存在，删除缓存
        if (Objects.isNull(bmOrderDTO)) {
            RedisUtils.deleteObject(key);
            return null;
        }

        if (bmOrderDTO.getOrderStatus() != OrderStatus.REFUND_APPLY) {
            return null;
        }
        return bmOrderDTO;
    }

    /**
     * 保存退款详细记录信息
     *
     * @param refundId            退款订单id
     * @param wxPayRefundQueryDTO 微信支付退款查询数据传输对象
     */
    private Long saveRefundInfo(Long refundId, WxPayRefundQueryDTO wxPayRefundQueryDTO) {
        BmOrderRefund bmOrderRefund = new BmOrderRefund();
        bmOrderRefund.setId(IDGenerator.next());
        bmOrderRefund.setRefundId(String.valueOf(refundId));
        bmOrderRefund.setOutRefundNo(Long.valueOf(wxPayRefundQueryDTO.getOut_refund_no()));
        bmOrderRefund.setTransactionId(wxPayRefundQueryDTO.getTransaction_id());
        bmOrderRefund.setOutTradeNo(Long.valueOf(wxPayRefundQueryDTO.getOut_trade_no()));
        bmOrderRefund.setChannel(wxPayRefundQueryDTO.getChannel());
        bmOrderRefund.setUserReceivedAccount(wxPayRefundQueryDTO.getUser_received_account());
        bmOrderRefund.setSuccessTime(OffsetDateTime.parse(wxPayRefundQueryDTO.getSuccess_time()).toLocalDateTime());
        bmOrderRefund.setCreateTime(OffsetDateTime.parse(wxPayRefundQueryDTO.getCreate_time()).toLocalDateTime());
        bmOrderRefund.setStatus(wxPayRefundQueryDTO.getStatus());
        bmOrderRefund.setFundsAccount(wxPayRefundQueryDTO.getFunds_account());
        bmOrderRefund.setAmountRefund(String.valueOf(wxPayRefundQueryDTO.getAmount().getRefund() * 100));
        boolean a = bmOrderRefundService.save(bmOrderRefund);
        if (!a) {
            log.error("保存退款详细记录信息失败");
        }
        return bmOrderRefund.getId();
    }

}
