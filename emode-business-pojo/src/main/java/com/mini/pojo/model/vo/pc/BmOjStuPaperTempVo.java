package com.mini.pojo.model.vo.pc;

import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/5/20 14:59
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjStuPaperTempVo {

    @Schema(title = "草稿主键id")
    private Long id;

    @Schema(title = "唯一关联id 用户与作业的唯一关联键，便于同一个学生分配多套相同试卷区分")
    private Long onlyRelationId;

    @Schema(title = "试卷id")
    private Long paperId;

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "问题类型")
    private ProblemType problemType;

    @Schema(title = "语言类型")
    private CourseType courseType;

    @Schema(title = "用户输入")
    private String input;

}
