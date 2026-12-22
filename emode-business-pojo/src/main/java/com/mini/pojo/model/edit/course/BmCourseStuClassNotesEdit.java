package com.mini.pojo.model.edit.course;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhl
 * @create 2024/12/31 13:27
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmCourseStuClassNotesEdit {

    /**
     * 课程id
     */
    @NotNull(message = "课程id不可为空")
    @Schema(title = "课程id")
    private Long courseId;

    /**
     * 讲义 list
     */
    @Schema(title = "讲义id")
    private List<Long> handoutsIdList;

    /**
     * 作业 list
     */
    @Schema(title = "作业id")
    private List<Long> taskIdList;

}
