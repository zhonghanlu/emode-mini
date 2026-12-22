package com.mini.common.utils.wx.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/8/6 16:56
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class WxPayRefundQueryDTO {

    /**
     * 【微信支付退款单号】
     */
    private String refund_id;

    /**
     * 【商户退款单号】
     */
    private String out_refund_no;

    /**
     * 【微信支付订单号】
     */
    private String transaction_id;

    /**
     * 【商户订单号】
     */
    private String out_trade_no;

    /**
     * 【退款渠道】
     * ORIGINAL: 原路退款
     * <p>
     * BALANCE: 退回到余额
     * <p>
     * OTHER_BALANCE: 原账户异常退到其他余额账户
     * <p>
     * OTHER_BANKCARD: 原银行卡异常退到其他银行卡(发起异常退款成功后返回)
     */
    private String channel;

    /**
     * 【退款入账账户】
     */
    private String user_received_account;


    /**
     * 【退款成功时间】
     */
    private String success_time;

    /**
     * 【创建时间】
     */
    private String create_time;

    /**
     * 【退款状态】
     * SUCCESS: 退款成功
     * <p>
     * CLOSED: 退款关闭
     * <p>
     * PROCESSING: 退款处理中
     * <p>
     * ABNORMAL: 退款异常，退款到银行发现用户的卡作废或者冻结了，导致原路退款银行卡失败，可前往商户平台-交易中心，手动处理此笔退款，可参考： 退款异常的处理，或者通过发起异常退款接口进行处理。
     */
    private String status;

    /**
     * 【资金账户】
     */
    private String funds_account;

    /**
     * 【退款金额】
     */
    private Amount amount;

    /**
     * 【优惠退款信息】
     */
    private List<Object> promotion_detail;

}
