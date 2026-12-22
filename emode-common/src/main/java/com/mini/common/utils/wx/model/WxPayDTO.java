package com.mini.common.utils.wx.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * @Author : zhl
 * @Date: 2025/4/8 19:18
 * @Description: 微信JSAPI/小程序下单
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class WxPayDTO {

    /**
     * appId  【必填】
     */
    private String appid;

    /**
     * 商户号  【必填】
     */
    private String mchid;

    /**
     * 订单描述  【必填】
     */
    private String description;

    /**
     * 商户订单号  【必填】
     */
    @JsonProperty("out_trade_no")
    private String outTradeNo;

    /**
     * 订单失效时间  【选填】
     */
    @JsonProperty("time_expire")
    private String timeExpire;

    /**
     * 附加数据  【选填】
     */
    private String attach;

    /**
     * 通知地址  【必填】
     */
    @JsonProperty("notify_url")
    private String notifyUrl;

    /**
     * 订单优惠标记  【选填】
     */
    @JsonProperty("goods_tag")
    private String goodsTag;

    /**
     * 电子发票入口开放标识  【选填】
     */
    @JsonProperty("support_fapiao")
    private Boolean supportFapiao;

    /**
     * 订单金额  【必填】
     */
    private Amount amount;

    /**
     * 支付者  【必填】
     */
    private Payer payer;

    /**
     * 详细商品信息  【选填】
     */
    private Map<String, Object> detail;

    /**
     * 场景信息  【选填】
     */
    @JsonProperty("scene_info")
    private Map<String, Object> sceneInfo;

    /**
     * 结算信息  【选填】
     */
    @JsonProperty("settle_info")
    private Map<String, Object> settleInfo;

}
