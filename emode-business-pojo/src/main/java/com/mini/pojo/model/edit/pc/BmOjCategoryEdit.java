package com.mini.pojo.model.edit.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/4/21 14:51
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjCategoryEdit {

    @NotNull(message = "分类主键id不能为空")
    @Schema(title = "主键id")
    private Long id;

    @NotNull(message = "父级id不能为空")
    @Schema(title = "父级id")
    private Long parentId;

    @Schema(title = "分类名称")
    private String categoryName;

}
