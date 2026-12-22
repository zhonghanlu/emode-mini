package com.mini.oj.judge.param;

import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.SubmitType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 负责判题业务上下文参数传递
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JudgeContext {

    /**
     * 唯一标识符
     */
    private String uniqueId;

    private CourseType language;

    private String code;

    private Long problemId;

    private Long bmSubmitId;

    private SubmitType submitType;
}
