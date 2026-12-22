package com.mini.pojo.model.vo.operate;

import com.mini.common.enums.str.CourseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/8/11 16:40
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmClassHourReportDetailVo {

    @Schema(title = "学生id")
    private Long stuId;

    @Schema(title = "学生名称")
    private String stuName;

    @Schema(title = "课时数")
    private Long classHour;

    @Schema(title = "课时类型")
    private CourseType courseType;

    @Schema(title = "课时处理方")
    private String classHourHandler;
}
