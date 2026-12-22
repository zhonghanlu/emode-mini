package com.mini.pojo.model.dto.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/21 13:53
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjOperationDTO {

    @Schema(title = "主键id")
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
