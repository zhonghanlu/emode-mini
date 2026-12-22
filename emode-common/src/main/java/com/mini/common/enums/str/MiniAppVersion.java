package com.mini.common.enums.str;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mini.common.enums.converter.StringEnum;

import java.util.Arrays;

/**
 * @Author : zhl
 * @Date: 2024/12/3 21:43
 * @Description:
 */
public enum MiniAppVersion implements StringEnum {

    // 开发
    DEVELOP("develop"),
    // 体验
    TRIAL("trial"),
    // 线上
    RELEASE("release");

    private final String value;

    MiniAppVersion(String value) {
        this.value = value;
    }

    @JsonCreator
    public static MiniAppVersion get(String val) {
        return Arrays.stream(values()).filter(e -> e.getStringValue().equalsIgnoreCase(val)).findFirst().orElse(null);
    }

    @JsonValue
    @Override
    public String getStringValue() {
        return value;
    }
}
