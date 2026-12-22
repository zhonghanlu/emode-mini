package com.mini.pojo.model.request.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/4/21 14:50
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjCategoryRequest {

    @NotNull(message = "父级id不可为空")
    @Schema(title = "父级id 顶级为0")
    private Long parentId;

    @NotBlank(message = "分类名称不可为空")
    @Schema(title = "分类名称")
    private String categoryName;

}
