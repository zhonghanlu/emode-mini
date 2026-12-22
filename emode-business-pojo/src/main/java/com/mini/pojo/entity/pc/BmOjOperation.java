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
 * 编程题目详情
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
@Schema(description = "编程题目详情")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("bm_oj_operation")
public class BmOjOperation implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "操作题的问题id")
    private Long problemId;

    @Schema(title = "内存限制")
    private Integer memoryLimit;

    @Schema(title = "时间限制")
    private Integer timeLimit;

    @Schema(title = "题目标题")
    private String title;

    @Schema(title = "输入")
    private String input;

    @Schema(title = "输出")
    private String output;

    @Schema(title = "样例输入")
    private String exampleInput;

    @Schema(title = "样例输出")
    private String exampleOutput;
}
