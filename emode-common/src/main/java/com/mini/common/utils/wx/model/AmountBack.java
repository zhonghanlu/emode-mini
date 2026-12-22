package com.mini.common.utils.wx.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @Author : zhl
 * @Date: 2025/4/8 19:53
 * @Description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class AmountBack {

    /**
     * 总金额 X100
     */
    private Integer total;

    /**
     * 币种 CNY
     */
    private String currency;

    /**
     * 用户支付金额 X100
     */
    private Integer payer_total;

    /**
     * 用户支付币种 CNY
     */
    private String payer_currency;
}
