package com.mini.pojo.model.edit.course;

import com.mini.pojo.model.request.course.BmCourseRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 课表主表
 * </p>
 *
 * @author zhl
 * @since 2024-11-19
 */
@Schema(description = "课表主表")
@Data
@EqualsAndHashCode(callSuper = false)
public class BmCourseScheduleEdit {

    @NotNull(message = "课表主键id不可为空")
    @Schema(title = "主键 id")
    private Long id;

    @Schema(title = "课表名称")
    private String curScheduleName;

    @Schema(title = "课表开始时间")
    private LocalDateTime curScheduleStarTime;

    @Schema(title = "课表结束时间")
    private LocalDateTime curScheduleEndTime;

    @Schema(title = "详细课程信息")
    private List<BmCourseRequest> bmCourseRequestList;
}
