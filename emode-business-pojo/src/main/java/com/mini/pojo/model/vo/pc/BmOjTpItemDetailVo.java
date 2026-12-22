package com.mini.pojo.model.vo.pc;

import com.mini.common.enums.str.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/23 15:11
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjTpItemDetailVo {

    @Schema(title = "问题类型")
    private ProblemType problemType;

    @Schema(title = "简单题目试卷详情数据")
    private List<SimpleProblemPaperVo> simpleProblemPaperVoList;

    @Schema(title = "操作题目试卷详情数据 编程题目")
    private List<OperationProblemPaperVo> operationProblemPaperVoList;
}
