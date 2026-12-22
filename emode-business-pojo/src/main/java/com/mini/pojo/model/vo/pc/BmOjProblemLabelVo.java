package com.mini.pojo.model.vo.pc;

import com.mini.common.enums.str.ProblemType;
import com.mini.common.enums.str.YesOrNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/22 11:25
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjProblemLabelVo {

    @Schema(title = "主键 id")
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

    @Schema(title = "题目状态")
    private YesOrNo problemStatus;

    @Schema(title = "分类名称")
    private String problemCategory;

    @Schema(title = "本级id")
    private Long problemCategoryId;

    @Schema(title = "多级 连带父级")
    private String problemCategoryAncestors;

    @Schema(title = "提交量")
    private Integer problemSubNum;

    @Schema(title = "通过量")
    private Integer problemAcNum;

    @Schema(title = "是否已提交正确答案")
    private boolean isAnswered;

    @Schema(title = "标签列表")
    private List<BmOjLabelSimpleVo> labelList;

}
