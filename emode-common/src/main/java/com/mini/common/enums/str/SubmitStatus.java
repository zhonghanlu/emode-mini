package com.mini.common.enums.str;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mini.common.enums.converter.StringEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author zhl
 * @create 2025/4/17 17:28
 * @Ddescription: 参考HOJ状态枚举，以及原始枚举值为go-judge
 */
@Getter
public enum SubmitStatus implements StringEnum {

    // 提交失败
    STATUS_NOT_SUBMITTED("Not Submitted"),
    STATUS_CANCELLED("Cancelled"),
    STATUS_PRESENTATION_ERROR("Presentation Error"),
    STATUS_COMPILE_ERROR("Compile Error"),
    STATUS_WRONG_ANSWER("Wrong Answer"),
    STATUS_ACCEPTED("Accepted"),
    STATUS_TIME_LIMIT_EXCEEDED("Time Limit Exceeded"),
    STATUS_MEMORY_LIMIT_EXCEEDED("Memory Limit Exceeded"),
    STATUS_RUNTIME_ERROR("Runtime Error"),
    STATUS_SYSTEM_ERROR("System Error"),
    STATUS_PENDING("Pending"),
    STATUS_COMPILING("Compiling"),
    // 正在等待结果
    STATUS_JUDGING("Judging"),
    STATUS_PARTIAL_ACCEPTED("Partial Accepted"),
    STATUS_SUBMITTING("Submitting"),
    STATUS_SUBMITTED_FAILED("Submitted Failed"),
    STATUS_NULL("No Status");

    private final String value;

    SubmitStatus(String value) {
        this.value = value;
    }

    @JsonCreator
    public static SubmitStatus get(String val) {
        return Arrays.stream(values()).filter(e -> e.getStringValue().equalsIgnoreCase(val)).findFirst().orElse(null);
    }

    @JsonValue
    @Override
    public String getStringValue() {
        return value;
    }

}
