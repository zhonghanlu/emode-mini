package com.mini.pojo.model.dto.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/21 16:18
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjLabelDTO {

    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "分类id")
    private Long categoryId;

    @Schema(title = "分类名称")
    private String categoryName;

    @Schema(title = "包含的分类id")
    private String categoryAncestors;

    @Schema(title = "标签名称")
    private String labelName;

}
