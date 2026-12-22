package com.mini.pojo.model.vo.pc;

import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Set;

/**
 * @author zhl
 * @create 2025/9/11 17:31
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjSubmitHistoryPaperDetailVo {

    @Schema(title = "提交内容与试卷答案")
    private List<BmPaperSubmitContentAnswer> bmPaperSubmitContentAnswerList;

    @Schema(title = "试卷详情")
    private BmOjTestPaperDetailVo bmOjTestPaperDetailVo;


    @Data
    @EqualsAndHashCode(callSuper = false)
    public static class BmPaperSubmitContentAnswer {

        @Schema(title = "问题id")
        private Long problemId;

        @Schema(title = "问题类型")
        private ProblemType problemType;

        @Schema(title = "语种")
        private CourseType language;

        @Schema(title = "用户提交的答案-选择题型")
        private Set<Long> optionId;

        @Schema(title = "系统答案-选择题型;操作题没有标准答案")
        private Set<Long> answerIdList;

        @Schema(title = "用户提交的答案-操作题型")
        private String submitCode;
    }
}
