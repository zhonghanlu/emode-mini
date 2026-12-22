package com.mini.pojo.entity.pc;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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
 * 课程试卷学生关联表
 * </p>
 *
 * @author zhl
 * @since 2025-05-09
 */
@Schema(description = "课程试卷学生关联表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("bm_oj_course_stu_paper")
public class BmOjCourseStuPaper extends CommonEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "课程id")
    private Long courseId;

    @Schema(title = "学生id")
    private Long stuId;

    @Schema(title = "试卷id")
    private Long paperId;

    @Schema(title = "完成状态")
    private YesOrNo status;


}
