package com.mini.common.enums.str;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mini.common.enums.converter.StringEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author zhl
 * @create 2025/4/17 17:31
 */
@Getter
public enum TestPaperType implements StringEnum {

    // 系统评定
    SYSTEM_REVIEW("system_review"),
    // 他人评定
    OTHER_REVIEW("other_review");

    private final String value;

    TestPaperType(String value) {
        this.value = value;
    }

    @JsonCreator
    public static TestPaperType get(String val) {
        return Arrays.stream(values()).filter(e -> e.getStringValue().equalsIgnoreCase(val)).findFirst().orElse(null);
    }

    @JsonValue
    @Override
    public String getStringValue() {
        return value;
    }

}
