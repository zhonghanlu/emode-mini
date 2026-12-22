package com.mini.pojo.entity.pc;

import com.baomidou.mybatisplus.annotation.TableName;
import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.ProblemType;
import com.mini.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 用户试卷草稿表
 * </p>
 *
 * @author zhl
 * @since 2025-05-12
 */
@Schema(description = "用户试卷草稿表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("bm_oj_stu_paper_temp")
public class BmOjStuPaperTemp extends CommonEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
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

    @Schema(title = "用户id")
    private Long stuId;
}
