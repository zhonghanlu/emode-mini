package com.mini.pojo.entity.pc;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 学生OJ账户表
 * </p>
 *
 * @author zhl
 * @since 2025-04-24
 */
@Schema(description = "学生OJ账户表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("bm_user_oj")
public class BmUserOj implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    @Schema(title = "学生id")
    private Long stuId;

    @Schema(title = "系统用户id")
    private Long userId;
}
