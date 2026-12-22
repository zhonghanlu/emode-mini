package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhonghanlu
 * @date 2025年4月23日16:12:46
 * 操作题目 编程题目
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class OperationProblemPaperVo {
    @Schema(title = "题目主键id")
    private Long problemId;

    @Schema(title = "问题分值")
    private Integer problemScore;

    @Schema(title = "问题描述")
    private String problemDescription;

    @Schema(title = "操作题详情")
    private BmOjOperationVo bmOjOperationVo;

    @Schema(title = "用例详情")
    private List<BmOjCaseDetailVo> bmOjCaseDetailVoList;
}
