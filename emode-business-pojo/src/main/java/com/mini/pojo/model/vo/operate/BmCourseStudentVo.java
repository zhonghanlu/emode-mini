package com.mini.pojo.model.vo.operate;

import com.mini.common.enums.str.CourseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/7/30 15:37
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmCourseStudentVo {

    /**
     * 课程类型
     */
    @Schema(title = "课程类型")
    private CourseType courseType;

    /**
     * 学生数量
     */
    @Schema(title = "学生数量")
    private Integer studentCount;

    /**
     * 学生占比
     */
    @Schema(title = "学生占比")
    private String proportion;
}
