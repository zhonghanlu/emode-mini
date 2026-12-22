package com.mini.pojo.model.vo.business;

import com.mini.common.enums.str.CourseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/3/31 16:13
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmCourseProfileVo {

    @Schema(title = "学生 id")
    private Long stuId;

    @Schema(title = "学生姓名")
    private String stuName;

    @Schema(title = "学生头像")
    private String stuAvatarUrl;

    @Schema(title = "课程名称")
    private String className;

    @Schema(title = "课程图片地址")
    private String classFileUrl;

    @Schema(title = "课程类型")
    private CourseType courseType;

    @Schema(title = "剩余课时")
    private Long residueHour;

    @Schema(title = "消耗课时")
    private Long expendHour;

    @Schema(title = "总课时")
    private Long sumHour;

}
