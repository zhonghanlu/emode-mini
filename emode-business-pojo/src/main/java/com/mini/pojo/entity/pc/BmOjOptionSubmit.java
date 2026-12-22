package com.mini.pojo.entity.pc;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mini.common.enums.str.SubmitType;
import com.mini.common.enums.str.YesOrNo;
import com.mini.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 学生选择题提交记录表
 * </p>
 *
 * @author zhl
 * @since 2025-05-09
 */
@Schema(description = "学生选择题提交记录表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("bm_oj_option_submit")
public class BmOjOptionSubmit extends CommonEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "学生id")
    private Long stuId;

    @Schema(title = "作答状态 yes no 对与错")
    private YesOrNo answerStatus;

    @Schema(title = "唯一关联id，用户与试卷的单次id")
    private Long onlyRelationId;

    @Schema(title = "试卷id")
    private Long paperId;

    @Schema(title = "提交类型")
    private SubmitType submitType;

    @Schema(title = "用户输入")
    private String optionInput;

    @Schema(title = "问题答案")
    private String optionAnswer;

    @Schema(title = "得分")
    private Integer score;
}
