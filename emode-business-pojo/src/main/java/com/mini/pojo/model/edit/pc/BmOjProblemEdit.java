package com.mini.pojo.model.edit.pc;

import com.mini.pojo.model.request.pc.BmOjOptionAnswerEdit;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhl
 * @create 2025/4/18 13:34
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjProblemEdit {

    @NotNull(message = "主键 id不能为空")
    @Schema(title = "主键 id")
    private Long id;

    @Schema(title = "问题描述")
    private String problemDescription;

    @Schema(title = "问题分值")
    private Integer problemScore;

    @Schema(title = "问题难易等级")
    private Integer problemLevel;

    @Schema(title = "本级id")
    private Long problemCategoryId;

    @Schema(title = "标签idList")
    private List<Long> problemLabelIdList;

    @Schema(title = "操作题详情 仅为操作题需要传入")
    private BmOjOperationDetailEdit bmOjOperationRequest;

    @Schema(title = "问题为非操作类型时必填 问题选项")
    private List<BmOjOptionAnswerEdit> bmOjOptionRequestList;
}
