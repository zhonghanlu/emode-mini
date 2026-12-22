package com.mini.biz.app.business;

import com.mini.common.enums.str.OrderStatus;
import com.mini.common.queue.RedisDelayedQueueListener;
import com.mini.core.config.PaymentAppender;
import com.mini.manager.service.BmOrderService;
import com.mini.manager.service.BmPatriarchService;
import com.mini.pojo.model.dto.org.BmPatriarchDTO;
import com.mini.pojo.model.dto.sale.BmOrderDTO;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 订单支付过期监听
 */
@Component
@Slf4j
public class OrderPayExpirationListener implements RedisDelayedQueueListener<String> {

    @Resource
    private BmOrderService bmOrderService;

    @Resource
    private BmPatriarchService bmPatriarchService;

    private static final Logger paylogger = LoggerFactory.getLogger(PaymentAppender.class);

    @Override
    public void invoke(String orderId) {

        log.info("订单支付超时监听，订单号：{}", orderId);

        BmOrderDTO bmOrderDTO = bmOrderService.selectById(Long.parseLong(orderId));
        if (Objects.nonNull(bmOrderDTO) && OrderStatus.TO_PAID.equals(bmOrderDTO.getOrderStatus())) {
            bmOrderDTO.setOrderStatus(OrderStatus.EXPIRED_PAID);
            bmOrderService.update(bmOrderDTO);
            paylogger.info("归属手机号：【{}】；订单支付超时，订单号：{}", bmOrderDTO.getOrderPhone(), orderId);
            // 恢复拉新金额
            String orderPhone = bmOrderDTO.getOrderPhone();
            BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectByPhone(orderPhone);
            bmPatriarchDTO.setPullAmount(bmPatriarchDTO.getPullAmount() + bmOrderDTO.getOrderReducedPrice());
            bmPatriarchService.update(bmPatriarchDTO);
            // 微信方关闭订单 TODO
        }

    }
}
