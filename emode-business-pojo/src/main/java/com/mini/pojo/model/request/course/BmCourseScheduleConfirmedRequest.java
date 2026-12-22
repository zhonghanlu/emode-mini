package com.mini.pojo.model.request.course;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mini.common.enums.str.CurScheduleType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author zhl
 * @create 2024/12/27 16:43
 */
@Data
public class BmCourseScheduleConfirmedRequest {

    @NotBlank(message = "课表名称不能为空")
    @Schema(title = "课表名称")
    private String curScheduleName;

    @NotNull(message = "课表开始时间不能为空")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "课表开始时间")
    private LocalDateTime curScheduleStarTime;

    @NotNull(message = "课表结束时间不能为空")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "课表结束时间")
    private LocalDateTime curScheduleEndTime;

    @Schema(title = "课表类型:默认为日常")
    private CurScheduleType curScheduleType;

    @NotNull(message = "课程详细不能为空")
    @Schema(title = "详细课程信息")
    private List<BmCourseRequest> bmCourseRequestList;

}
