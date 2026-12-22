package com.mini.pojo.model.request.course;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/5/9 13:42
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmCourseDistributeOjHomeworkRequest {

    @NotNull(message = "课程id不可为空")
    @Schema(title = "课程id")
    private Long courseId;

    @NotNull(message = "试卷id不可为空")
    @Schema(title = "试卷id")
    private Long paperId;

}
