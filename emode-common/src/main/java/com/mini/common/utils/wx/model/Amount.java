package com.mini.common.utils.wx.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Objects;

/**
 * @Author : zhl
 * @Date: 2025/4/8 19:53
 * @Description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class Amount {

    /**
     * 退款金额 X100
     */
    private Integer refund;

    /**
     * 总金额 X100
     */
    private Integer total;

    /**
     * 退款出资账户及金额
     */
    private List<Object> from;

    /**
     * 币种 CNY
     */
    private String currency;

    /**
     * 用户支付金额 X100
     */
    private Integer payer_total;

    /**
     * 【用户退款金额】
     */
    private Integer payer_refund;

    /**
     * 【应结退款金额】
     */
    private Integer settlement_refund;

    /**
     * 【应结订单金额】
     */
    private Integer settlement_total;

    /**
     * 【优惠退款金额】
     */
    private Integer discount_refund;

    /**
     * 【手续费退款金额】
     */
    private Integer refund_fee;

    /**
     * 构造方法 预支付订单
     */
    public Amount(int total, String cny) {
        this.total = total;
        this.currency = cny;
    }
}
