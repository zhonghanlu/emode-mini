package com.mini.pojo.entity.pc;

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
 * 单选、多选、判断选项表
 *
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Schema(description = "单选、多选、判断选项表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("bm_oj_p_option")
public class BmOjPOption implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "问题选项：例如A、B、C；判断为yes,no")
    private String problemOption;

    @Schema(title = "问题选项内容,选择为选择内容，判断值为yes，no")
    private String problemOContent;


}
