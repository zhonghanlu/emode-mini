package com.mini.pojo.model.dto.pc;

import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/9/15 16:46
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjSubmitPaperDTO {

    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "题目主键id")
    private Long problemId;

    @Schema(title = "问题类型")
    private ProblemType problemType;

    @Schema(title = "用户提交的答案-操作题型")
    private String submitCode;

    @Schema(title = "语种")
    private CourseType language;
}
