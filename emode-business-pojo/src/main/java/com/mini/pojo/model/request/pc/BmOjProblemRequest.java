package com.mini.pojo.model.request.pc;

import com.mini.common.enums.str.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhl
 * @create 2025/4/18 11:14
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjProblemRequest {

    @NotNull(message = "问题类型不可为空")
    @Schema(title = "问题类型：单选：S_CHOICE；多选：M_CHOICE；判断：ESTIMATE；操作：OPERATION")
    private ProblemType problemType;

    @NotBlank(message = "问题描述不可为空")
    @Schema(title = "问题描述")
    private String problemDescription;

    @NotNull(message = "问题分值不可为空")
    @Schema(title = "问题分值")
    private Integer problemScore;

    @NotNull(message = "问题难易等级不可为空")
    @Schema(title = "问题难易等级")
    private Integer problemLevel;

    @NotNull(message = "问题分类Id不可为空")
    @Schema(title = "多级")
    private Long problemCategoryId;

    @NotNull(message = "问题标签id不可为空")
    @Schema(title = "问题标签")
    private List<Long> problemLabelIdList;

    @Schema(title = "问题为非操作类型时必填 问题选项")
    private List<BmOjOptionRequest> bmOjOptionRequestList;

    @Schema(title = "问题为操作类型时必填")
    private BmOjOperationRequest bmOjOperationRequest;

    @Schema(title = "问题操作类型题目时必填 测试用例")
    private List<BmOjCaseRequest> bmOjCaseRequestList;
}
