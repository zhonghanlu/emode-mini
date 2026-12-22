package com.emode.plugin.wx.enums;

import lombok.Getter;

/**
 * @author zhl
 * @create 2025/6/5 16:43
 */
@Getter
public enum WxPayStatus {

    // 成功
    SUCCESS("success"),

    // 失败
    FAIL("fail");

    private String value;

    WxPayStatus(String value) {
        this.value = value;
    }
}
