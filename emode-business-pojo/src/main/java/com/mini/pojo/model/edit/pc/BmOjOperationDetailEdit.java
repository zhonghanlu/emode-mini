package com.mini.pojo.model.edit.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/4/22 16:26
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjOperationDetailEdit {

    @NotNull(message = "操作题详细信息id不能为空")
    @Schema(title = "主键id")
    private Long operationId;

    @Schema(title = "操作题的问题id")
    private Long problemId;

    @Schema(title = "内存限制")
    private Integer memoryLimit;

    @Schema(title = "时间限制")
    private Integer timeLimit;

    @Schema(title = "题目标题")
    private String title;

    @Schema(title = "输入")
    private String input;

    @Schema(title = "输出")
    private String output;

    @Schema(title = "样例输入")
    private String exampleInput;

    @Schema(title = "样例输出")
    private String exampleOutput;

}
