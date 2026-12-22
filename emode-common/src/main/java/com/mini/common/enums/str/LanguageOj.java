package com.mini.common.enums.str;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mini.common.enums.converter.StringEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author zhl
 * @create 2025/8/26 9:20
 */
@Getter
public enum LanguageOj implements StringEnum {
    // Python
    PYTHON("python"),
    // C++
    CPP("cpp"),
    // other
    OTHER("other");

    private final String value;

    LanguageOj(String value) {
        this.value = value;
    }

    @JsonCreator
    public static LanguageOj get(String val) {
        return Arrays.stream(values()).filter(e -> e.getStringValue().equalsIgnoreCase(val)).findFirst().orElse(null);
    }

    @JsonValue
    @Override
    public String getStringValue() {
        return value;
    }
}
