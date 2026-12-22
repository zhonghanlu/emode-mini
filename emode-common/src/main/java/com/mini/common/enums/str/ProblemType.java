package com.mini.common.enums.str;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mini.common.enums.converter.StringEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author zhl
 * @create 2025/4/17 17:25
 */
@Getter
public enum ProblemType implements StringEnum {

    // 单选
    S_CHOICE("s_choice"),

    // 多选
    M_CHOICE("m_choice"),

    // 判断
    ESTIMATE("estimate"),

    // 操作
    OPERATION("operation");

    private String value;

    ProblemType(String value) {
        this.value = value;
    }

    @JsonCreator
    public static ProblemType get(String val) {
        return Arrays.stream(values()).filter(e -> e.getStringValue().equalsIgnoreCase(val)).findFirst().orElse(null);
    }

    @JsonValue
    @Override
    public String getStringValue() {
        return value;
    }

}
