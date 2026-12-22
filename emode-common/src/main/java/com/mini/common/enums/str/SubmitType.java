package com.mini.common.enums.str;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mini.common.enums.converter.StringEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author zhl
 * @create 2025/5/9 14:31
 */
@Getter
public enum SubmitType implements StringEnum {

    // SIMPLE
    SIMPLE("simple"),
    // PAPER
    PAPER("paper");

    private String value;

    SubmitType(String value) {
        this.value = value;
    }

    @JsonCreator
    public static SubmitType get(String val) {
        return Arrays.stream(values()).filter(e -> e.getStringValue().equalsIgnoreCase(val)).findFirst().orElse(null);
    }

    @JsonValue
    @Override
    public String getStringValue() {
        return value;
    }

}
