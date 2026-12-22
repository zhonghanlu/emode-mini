package com.mini.pojo.model.query.org;

import com.mini.common.enums.str.CourseType;
import com.mini.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/5/14 15:53
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmStuConsumeClassHourQuery extends PageQuery {

    @NotNull(message = "学生id不可为空")
    @Parameter(description = "学生id")
    private Long stuId;

    @NotNull(message = "课程类型不可为空")
    @Parameter(description = "课程类型")
    private CourseType courseType;

}
