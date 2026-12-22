package com.mini.pojo.model.vo.org;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mini.common.enums.str.CourseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/5/14 15:52
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmStuConsumeClassHourVo {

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

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(name = "创建时间", type = "LocalDateTime")
    private LocalDateTime createTime;

}
