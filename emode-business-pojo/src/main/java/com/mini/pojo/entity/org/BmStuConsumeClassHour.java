package com.mini.pojo.entity.org;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mini.common.enums.str.CourseType;
import com.mini.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 学生课时消耗表
 * </p>
 *
 * @author zhl
 * @since 2025-05-14
 */
@Schema(description = "学生课时消耗表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("bm_stu_consume_class_hour")
public class BmStuConsumeClassHour extends CommonEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "学生id")
    private Long stuId;

    @Schema(title = "学生姓名")
    private String stuName;

    @Schema(title = "消耗课时")
    private Long consumeClassHour;

    @Schema(title = "消耗课时类型")
    private CourseType classHourType;

    @Schema(title = "消耗课程id")
    private Long curId;

    @Schema(title = "消耗的课程名称")
    private String curName;
}
