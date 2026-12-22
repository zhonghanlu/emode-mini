package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhonghanlu
 * @date 2025年4月23日16:13:34
 * 简单问题试卷详情数据 单选 多选 判断
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SimpleProblemPaperVo {
    @Schema(title = "题目主键id")
    private Long problemId;

    @Schema(title = "问题分值")
    private Integer problemScore;

    @Schema(title = "问题描述")
    private String problemDescription;

    @Schema(title = "选项列表")
    private List<BmOjOptionDetailVo> bmOjOptionDetailVoList;
}
