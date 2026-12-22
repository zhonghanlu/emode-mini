package com.mini.common.utils.wx.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * @author zhl
 * @create 2025/8/6 17:33
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class WxRefundApplyDTO {

    /**
     * 【微信支付订单号】 二选其一
     */
    private String transaction_id;

    /**
     * 【商户订单号】 二选其一
     */
    private String out_trade_no;

    /**
     * 【商户退款单号】
     */
    private String out_refund_no;

    /**
     * 【退款原因】
     */
    private String reason;

    /**
     * 【退款通知url】
     */
    private String notify_url;

    /**
     * 【退款资金来源】
     * <p>
     * AVAILABLE: 仅对旧资金流商户适用(请参考旧资金流介绍区分)，传此枚举指定从可用余额账户出资，否则默认使用未结算资金退款。
     * <p>
     * UNSETTLED: 仅对出行预付押金退款适用，指定从未结算资金出资。
     */
    private String funds_account;

    /**
     * 【退款金额】
     */
    private Amount amount;

    /**
     * 【商品详情】
     */
    private Map<String, Object> goods_detail;

}
