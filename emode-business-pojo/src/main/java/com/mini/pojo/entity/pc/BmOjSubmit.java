package com.mini.pojo.entity.pc;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.SubmitStatus;
import com.mini.common.enums.str.SubmitType;
import com.mini.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 问题提交表
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Schema(description = "问题提交表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("bm_oj_submit")
public class BmOjSubmit extends CommonEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键 id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "学生id")
    private Long stuId;

    @Schema(title = "状态")
    private SubmitStatus status;

    @Schema(title = "唯一关联id，用户与试卷的单次id")
    private Long onlyRelationId;

    @Schema(title = "试卷id")
    private Long paperId;

    @Schema(title = "提交类型")
    private SubmitType submitType;

    @Schema(title = "作答耗时")
    private Long optTime;

    @Schema(title = "作答内存")
    private Long optMemory;

    @Schema(title = "得分")
    private Integer score;

    @Schema(title = "代码输入")
    private String codeInput;

    @Schema(title = "代码输出")
    private String codeOutput;

    @Schema(title = "语种")
    private CourseType language;
}
