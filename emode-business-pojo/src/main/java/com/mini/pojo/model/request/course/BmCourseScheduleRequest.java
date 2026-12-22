package com.mini.pojo.model.request.course;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mini.common.enums.str.CurScheduleType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * <p>
 * 课表主表
 * </p>
 *
 * @author zhl
 * @since 2024-11-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmCourseScheduleRequest {

    @NotNull(message = "课表开始时间不能为空")
    @Schema(title = "课表开始时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime curScheduleStarTime;

    @NotNull(message = "课表结束时间不能为空")
    @Schema(title = "课表结束时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime curScheduleEndTime;

    @Schema(title = "课表类型")
    private CurScheduleType curScheduleType;
}
