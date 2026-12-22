package com.mini.pojo.model.edit.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/6/17 14:44
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjProblemExplainEdit {

    @NotNull(message = "id不能为空")
    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "题解主体")
    private String explainContent;

}
