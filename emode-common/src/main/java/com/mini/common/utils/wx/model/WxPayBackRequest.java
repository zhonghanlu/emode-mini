package com.mini.common.utils.wx.model;


import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 微信支付回调请求参数
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class WxPayBackRequest {

    private String id;

    private String create_time;

    private String resource_type;

    private String event_type;

    private WeResourcedDTO resource;

    private String summary;
}
