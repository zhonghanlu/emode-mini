package com.mini.pojo.model.query.business;

import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.CurTutorType;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @Author : zhl
 * @Date: 2025/3/27 20:59
 * @Description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmTutorQuery {

    @NotNull(message = "学生id不能为空")
    @Parameter(description = "学生id")
    private Long stuId;

    @NotNull(message = "教师id不能为空")
    @Parameter(description = "教师id")
    private Long tutorId;

    @NotNull(message = "课时不能为空")
    @Parameter(description = "整数课时，默认乘10000,一小时就是一课时")
    private Long classHour;

    @NotNull(message = "课程类型不能为空")
    @Parameter(description = "课程类型")
    private CourseType courseType;

    @NotNull(message = "上课类型不能为空")
    @Parameter(description = "上课类型")
    private CurTutorType curTutorType;

}
