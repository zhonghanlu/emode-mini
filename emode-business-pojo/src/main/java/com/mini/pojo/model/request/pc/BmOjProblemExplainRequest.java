package com.mini.pojo.model.request.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/6/17 13:57
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjProblemExplainRequest {

    @NotNull(message = "题目id不能为空")
    @Schema(title = "题解题目id")
    private Long explainProblemId;

    @NotBlank(message = "题解主体不能为空")
    @Schema(title = "题解主体")
    private String explainContent;

}
