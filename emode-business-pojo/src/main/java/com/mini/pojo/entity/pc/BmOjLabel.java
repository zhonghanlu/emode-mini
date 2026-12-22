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
 * 题目标签值
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
@Schema(description = "题目标签值")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("bm_oj_label")
public class BmOjLabel implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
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
