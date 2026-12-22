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
 * 单选、多选、判断答案表
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
@Schema(description = "单选、多选、判断答案表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("bm_oj_answer")
public class BmOjAnswer implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "答案")
    private String answerVal;

    @Schema(title = "答案选项id")
    private Long answerOptionId;


}
