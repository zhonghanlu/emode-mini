package com.mini.pojo.model.query.pc;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mini.common.enums.str.CourseFileType;
import com.mini.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/12/12 13:39
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BmOjHandoutHomeworkQuery extends PageQuery {

    @NotNull(message = "文件类型不能为空")
    @Parameter(description = "文件类型", required = true)
    private CourseFileType courseFileType;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Parameter(description = "开始时间")
    private LocalDateTime startTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Parameter(description = "结束时间")
    private LocalDateTime endTime;

    @Parameter(description = "学生id", hidden = true)
    private Long stuId;

}
