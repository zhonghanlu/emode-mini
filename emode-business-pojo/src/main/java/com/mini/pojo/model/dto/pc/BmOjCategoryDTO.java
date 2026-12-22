package com.mini.pojo.model.dto.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/21 14:57
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjCategoryDTO {

    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "父级包含字段")
    private String ancestors;

    @Schema(title = "父级id 顶级为0")
    private Long parentId;

    @Schema(title = "分类名称")
    private String categoryName;
}
