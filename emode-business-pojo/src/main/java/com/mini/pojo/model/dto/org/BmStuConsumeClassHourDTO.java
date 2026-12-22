package com.mini.pojo.model.dto.org;

import com.mini.common.enums.str.CourseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/5/14 15:51
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmStuConsumeClassHourDTO {

    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "学生id")
    private Long stuId;

    @Schema(title = "学生姓名")
    private String stuName;

    @Schema(title = "消耗课时")
    private Long consumeClassHour;

    @Schema(title = "消耗课时类型")
    private CourseType classHourType;

    @Schema(title = "消耗课程id")
    private Long curId;

    @Schema(title = "消耗的课程名称")
    private String curName;

    @Schema(title = "班级名称")
    private String classGradeName;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

}
