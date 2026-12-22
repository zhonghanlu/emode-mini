package com.mini.pojo.model.vo.operate;

import com.mini.common.enums.str.CourseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/7/30 17:23
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmCourseHomeVo {

    @Schema(title = "主键 id")
    private Long id;

    @Schema(title = "课程类型")
    private CourseType courseType;

    @Schema(title = "课程名称")
    private String courseName;

    @Schema(title = "周几")
    private Integer weekOne;

    @Schema(title = "课程开始时间")
    private LocalDateTime courseStartTime;

    @Schema(title = "课程结束时间")
    private LocalDateTime courseEndTime;

    @Schema(title = "教室名称")
    private String classRoomName;

    @Schema(title = "班级名称")
    private String classGradeName;
}
