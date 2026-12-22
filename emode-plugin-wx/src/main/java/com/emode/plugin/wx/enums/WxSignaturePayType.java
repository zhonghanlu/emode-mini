package com.emode.plugin.wx.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.emode.common.enums.converter.StringEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author zhl
 * @create 2025/4/3 16:34
 */
@Getter
public enum WxSignaturePayType implements StringEnum {
    // app
    APP("APP"),

    // jsapi
    JSAPI("JSAPI"),

    // mini
    MINI("mini"),
    ;

    private String value;

    WxSignaturePayType(String value) {
        this.value = value;
    }

    @JsonCreator
    public static WxSignaturePayType get(String val) {
        return Arrays.stream(values()).filter(e -> e.getStringValue().equalsIgnoreCase(val)).findFirst().orElse(null);
    }

    @JsonValue
    @Override
    public String getStringValue() {
        return value;
    }
}
