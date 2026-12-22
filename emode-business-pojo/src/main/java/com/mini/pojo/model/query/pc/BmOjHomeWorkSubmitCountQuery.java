package com.mini.pojo.model.query.pc;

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
 * @create 2025/5/16 14:07
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjHomeWorkSubmitCountQuery {

    @NotNull(message = "开始时间不可为空")
    @Parameter(description = "开始时间，时间格式：yyyy-MM-dd HH:mm:ss，补零")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime yearStartTime;

    @NotNull(message = "结束时间不可为空")
    @Parameter(description = "结束时间，时间格式：yyyy-MM-dd HH:mm:ss，补零")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime yearEndTime;

    @NotNull(message = "周或月不可为空")
    @Parameter(description = "周或月 入参：week；month")
    private DayWeekMonth weekOrMonth;

}
