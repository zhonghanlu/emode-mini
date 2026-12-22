package com.mini.common.enums.str;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mini.common.enums.converter.StringEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author zhl
 * @create 2025/8/18 16:03
 */
@Getter
public enum CurScheduleType implements StringEnum {
    // 日常课表
    DAILY("daily"),
    // 假期课表
    HOLIDAY("holiday");

    private final String value;

    CurScheduleType(String value) {
        this.value = value;
    }

    @JsonCreator
    public static CurScheduleType get(String val) {
        return Arrays.stream(values()).filter(e -> e.getStringValue().equalsIgnoreCase(val)).findFirst().orElse(null);
    }

    @JsonValue
    @Override
    public String getStringValue() {
        return value;
    }
}
