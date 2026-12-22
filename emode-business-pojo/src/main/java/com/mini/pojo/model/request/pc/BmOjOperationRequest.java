package com.mini.pojo.model.request.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/4/21 13:49
 */
@Schema(description = "问题为操作类型时必填")
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjOperationRequest {

    @NotNull(message = "内存限制不可为空")
    @Schema(title = "内存限制")
    private Integer memoryLimit;

    @NotNull(message = "时间限制不可为空")
    @Schema(title = "时间限制")
    private Integer timeLimit;

    @NotBlank(message = "题目标题不可为空")
    @Schema(title = "题目标题")
    private String title;

    @NotBlank(message = "输入不可为空")
    @Schema(title = "输入")
    private String input;

    @NotBlank(message = "输出不可为空")
    @Schema(title = "输出")
    private String output;

    @NotBlank(message = "样例输入不可为空")
    @Schema(title = "样例输入")
    private String exampleInput;

    @NotBlank(message = "样例输出不可为空")
    @Schema(title = "样例输出")
    private String exampleOutput;

}
