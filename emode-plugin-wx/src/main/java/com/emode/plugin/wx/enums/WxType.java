package com.emode.plugin.wx.enums;

import com.emode.common.enums.converter.StringEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Arrays;

/**
 * 微信类型：公众号 / 小程序
 *
 * @author zhl
 */
@Getter
public enum WxType implements StringEnum {

    /**
     * 公众号
     */
    GZH("gzh"),

    /**
     * 小程序
     */
    MINI("app");

    private final String value;

    WxType(String value) {
        this.value = value;
    }

    @JsonCreator
    public static WxType get(String val) {
        return Arrays.stream(values()).filter(e -> e.getStringValue().equalsIgnoreCase(val)).findFirst().orElse(null);
    }

    @JsonValue
    @Override
    public String getStringValue() {
        return value;
    }
}
