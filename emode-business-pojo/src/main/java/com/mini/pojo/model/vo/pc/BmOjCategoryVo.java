package com.mini.pojo.model.vo.pc;

import com.mini.common.utils.TreeNode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/21 14:50
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjCategoryVo extends TreeNode<BmOjCategoryVo> {
    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "父级包含字段")
    private String ancestors;

    @Schema(title = "父级id")
    private Long parentId;

    @Schema(title = "分类名称")
    private String categoryName;
}
