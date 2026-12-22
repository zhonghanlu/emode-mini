package com.mini.pojo.model.edit.course;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2024/12/31 13:27
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmCourseStuClassPicEdit {

    /**
     * 课程id
     */
    @NotNull(message = "课程id不可为空")
    @Schema(title = "课程id")
    private Long courseId;

    @NotNull(message = "课程id不可为空")
    @Schema(title = "学生id")
    private Long stuId;

    @NotNull(message = "课中状态信息id不可为空")
    @Schema(title = "课中状态信息 图片id")
    private Long picId;

}
