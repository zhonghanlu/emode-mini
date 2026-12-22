package com.mini.pojo.entity.course;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mini.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 学生积分表
 * </p>
 *
 * @author zhl
 * @since 2026-03-17
 */
@Schema(description = "学生积分")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("bm_stu_score")
public class BmStuScore extends CommonEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键 id")
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    @Schema(title = "学生 id")
    private Long stuId;

    @Schema(title = "积分")
    private Long score;

}
