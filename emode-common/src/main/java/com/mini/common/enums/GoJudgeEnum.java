package com.mini.common.enums;

import lombok.Getter;

/**
 * @author zhl
 * @create 2025/11/28 10:55
 */
@Getter
public enum GoJudgeEnum {

    COMPILE("compile"),

    RUNTIME("run");

    private final String value;

    GoJudgeEnum(String value) {
        this.value = value;
    }
}
