package com.mini.pojo.model.edit.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/4/21 16:18
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjLabelEdit {

    @NotNull(message = "id不能为空")
    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "分类id")
    private Long categoryId;

    @Schema(title = "标签名称")
    private String labelName;

}
