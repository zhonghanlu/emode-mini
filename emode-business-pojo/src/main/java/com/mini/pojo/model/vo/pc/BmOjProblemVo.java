package com.mini.pojo.model.vo.pc;

import com.mini.common.enums.str.ProblemType;
import com.mini.common.enums.str.YesOrNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/18 11:10
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjProblemVo {

    @Schema(title = "题目概述 主键 id")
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

    @Schema(title = "提交量")
    private Integer problemSubNum;

    @Schema(title = "通过量")
    private Integer problemAcNum;

    @Schema(title = "题目状态")
    private YesOrNo problemStatus;

    @Schema(title = "标签列表")
    private List<BmOjLabelSimpleVo> bmOjLabelSimpleVoList;

    //=======================================================================

    @Schema(title = "简单题目详情：仅有题目类型为单选、多选、判断时有值")
    private SimpleProblemVo simpleProblemVo;

    @Schema(title = "操作类题目详情：仅有题目类型为操作时有值")
    private OperationProblemVo operationProblemVo;

    /**
     * 简单题目处理 单选 多选 判断
     */
    @Data
    @Builder
    @EqualsAndHashCode(callSuper = false)
    public static class SimpleProblemVo {
        @Schema(title = "选项列表")
        private List<BmOjOptionDetailVo> bmOjOptionDetailVoList;
        @Schema(title = "答案列表")
        private List<BmOjAnswerDetailVo> bmOjAnswerDetailVoList;
    }

    /**
     * 操作类题目
     */
    @Data
    @Builder
    @EqualsAndHashCode(callSuper = false)
    public static class OperationProblemVo {
        @Schema(title = "操作题详情")
        private BmOjOperationVo bmOjOperationVo;
        @Schema(title = "测试用例列表")
        private List<BmOjCaseDetailVo> bmOjCaseDetailVoList;
    }
}
