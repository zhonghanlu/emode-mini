package com.emode.common.enums.str;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.emode.common.enums.converter.StringEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author zhl
 * @create 2025/5/16 14:11
 */
@Getter
public enum DayWeekMonth implements StringEnum {

    // 天
    DAY("day"),

    // 周
    WEEK("week"),

    // 月
    MONTH("month");

    private String value;

    DayWeekMonth(String value) {
        this.value = value;
    }

    @JsonCreator
    public static DayWeekMonth get(String val) {
        return Arrays.stream(values()).filter(e -> e.getStringValue().equalsIgnoreCase(val)).findFirst().orElse(null);
    }

    @JsonValue
    @Override
    public String getStringValue() {
        return value;
    }

}
