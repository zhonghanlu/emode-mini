package com.mini.pojo.model.vo.pc;

import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * @author zhl
 * @create 2025/9/11 17:08
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjSubmitHistoryDetailVo {

    @Schema(title = "题目类型")
    private ProblemType problemType;

    @Schema(title = "用户提交的答案-选择题型")
    private Set<Long> optionIdList;

    @Schema(title = "用户提交的答案-操作题型")
    private String submitCode;

    @Schema(title = "代码归属语言-仅有编程题有值")
    private CourseType language;

    @Schema(title = "题目详情-包含答案列表-操作题没有答案")
    private BmOjProblemVo bmOjProblemVo;

}
