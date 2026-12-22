package com.mini.pojo.entity.pc;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mini.common.enums.str.ProblemType;
import com.mini.common.enums.str.YesOrNo;
import com.mini.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 问题表
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Schema(description = "问题表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("bm_oj_problem")
public class BmOjProblem extends CommonEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键 id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "问题编号")
    private Long problemNo;

    @Schema(title = "问题类型：单选：S_CHOICE；多选：M_CHOICE；判断：ESTIMATE；操作：OPERATION")
    private ProblemType problemType;

    @Schema(title = "问题描述")
    private String problemDescription;

    @Schema(title = "问题分值")
    private Integer problemScore;

    @Schema(title = "问题难易等级")
    private Integer problemLevel;

    @Schema(title = "多级")
    private String problemCategory;

    @Schema(title = "本级id")
    private Long problemCategoryId;

    @Schema(title = "多级 连带父级")
    private String problemCategoryAncestors;

    @Schema(title = "题目状态")
    private YesOrNo problemStatus;

    @Schema(title = "提交量")
    private Integer problemSubNum;

    @Schema(title = "通过量")
    private Integer problemAcNum;
}
