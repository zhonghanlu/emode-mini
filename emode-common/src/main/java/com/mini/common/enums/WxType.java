package com.mini.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mini.common.enums.converter.StringEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author zhl
 * @create 2025/6/19 17:20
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
    public String getStringValue() {
        return value;
    }
}
