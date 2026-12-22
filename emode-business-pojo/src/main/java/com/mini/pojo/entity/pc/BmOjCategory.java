package com.mini.pojo.entity.pc;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 题目的分类标签
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
@Schema(description = "题目的分类标签")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("bm_oj_category")
public class BmOjCategory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "父级包含字段")
    private String ancestors;

    @Schema(title = "父级id")
    private Long parentId;

    @Schema(title = "分类名称")
    private String categoryName;


}
