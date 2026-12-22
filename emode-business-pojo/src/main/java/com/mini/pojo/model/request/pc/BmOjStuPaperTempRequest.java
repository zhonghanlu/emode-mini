package com.mini.pojo.model.request.pc;

import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/5/12 15:40
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjStuPaperTempRequest {

    @NotNull(message = "问题id不能为空")
    @Schema(title = "问题id")
    private Long problemId;

    @NotBlank(message = "用户输入不能为空")
    @Schema(title = "用户输入")
    private String input;

    @Schema(title = "问题类型")
    private ProblemType problemType;

    @Schema(title = "语言类型")
    private CourseType courseType;

}
