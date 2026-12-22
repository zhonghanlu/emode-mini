package com.emode.plugin.wx.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.emode.common.enums.converter.StringEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author zhl
 * @create 2025/4/3 9:52
 * @desc 微信签名类型
 */
@Getter
public enum WxSignatureType implements StringEnum {
    // path
    PATH("path"),

    // body
    BODY("body"),

    // query
    QUERY("query"),

    // pic
    PIC("pic"),
    ;

    private String value;

    WxSignatureType(String value) {
        this.value = value;
    }

    @JsonCreator
    public static WxSignatureType get(String val) {
        return Arrays.stream(values()).filter(e -> e.getStringValue().equalsIgnoreCase(val)).findFirst().orElse(null);
    }

    @JsonValue
    @Override
    public String getStringValue() {
        return value;
    }
}
