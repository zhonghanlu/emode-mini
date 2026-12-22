package com.mini.pojo.model.query.business;

import com.mini.common.enums.str.ApplyStatus;
import com.mini.common.enums.str.CourseType;
import com.mini.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/8/5 16:57
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BmMyApplyQuery extends PageQuery {

    @Parameter(description = "学生id")
    private Long applyStuId;

    @Parameter(description = "教师id")
    private Long applyTutorId;

    @Parameter(description = "课程类型")
    private CourseType applySubject;

    @Parameter(description = "申请状态")
    private ApplyStatus applyStatus;
}
