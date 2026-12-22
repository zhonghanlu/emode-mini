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
public enum ClientType implements StringEnum {

    /**
     * 管理端Manager
     */
    MANAGER("manager"),

    /**
     * OJ答题端
     */
    OJ("oj");

    private final String value;

    ClientType(String value) {
        this.value = value;
    }

    @JsonCreator
    public static ClientType get(String val) {
        return Arrays.stream(values()).filter(e -> e.getStringValue().equalsIgnoreCase(val)).findFirst().orElse(null);
    }

    @JsonValue
    public String getStringValue() {
        return value;
    }
}
