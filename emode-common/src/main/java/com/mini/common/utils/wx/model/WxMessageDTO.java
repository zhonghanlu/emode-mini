package com.mini.common.utils.wx.model;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/12/15 13:23
 */
@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class WxMessageDTO {

    /**
     * 模板id
     */
    private String template_id;

    /**
     * 跳转页面
     */
    private String page;

    /**
     * 接收者（用户）的 openid
     */
    private String touser;

    /**
     * 模板内容，不填则下发空模板
     */
    private Object data;

    /**
     * 跳转小程序类型：developer为开发版；trial为体验版；formal为正式版；默认为正式版
     */
    private String miniprogram_state;

    /**
     * 进入小程序查看”的语言类型，支持zh_CN(简体中文)、en_US(英文)、zh_HK(繁体中文)、zh_TW(繁体中文)，默认为zh_CN
     */
    private String lang;

}
