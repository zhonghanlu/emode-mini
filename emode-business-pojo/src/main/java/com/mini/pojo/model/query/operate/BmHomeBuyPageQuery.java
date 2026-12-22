package com.mini.pojo.model.query.operate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mini.common.enums.str.DayWeekMonth;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/7/30 15:29
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmHomeBuyPageQuery {

    @NotNull(message = "开始时间不可为空")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Parameter(description = "开始时间", example = "2025-07-01 00:00:00")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不可为空")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Parameter(description = "结束时间", example = "2025-07-31 23:59:59")
    private LocalDateTime endTime;

    @NotNull(message = "请输入x轴范围标识")
    @Parameter(description = "day或者month day：按天统计，仅支持时间范围，month：按月统计，仅支持年范围")
    private DayWeekMonth dayWeekMonth;
}
