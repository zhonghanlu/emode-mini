package com.mini.pojo.model.dto.pc;

import com.mini.common.enums.str.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * @author zhl
 * @create 2025/9/15 15:59
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjSubmitPaperOptionDTO {

    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "题目主键id")
    private Long problemId;

    @Schema(title = "问题类型")
    private ProblemType problemType;

    @Schema(title = "用户提交的答案-选择题型")
    private Set<Long> optionIdList;

    @Schema(title = "用户提交的答案-String")
    private String optionInput;

    @Schema(title = "系统答案-选择题型;操作题没有标准答案")
    private Set<Long> answerIdList;

}
