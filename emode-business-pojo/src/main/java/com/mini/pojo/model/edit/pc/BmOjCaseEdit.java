package com.mini.pojo.model.edit.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/22 16:39
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjCaseEdit {

    @Schema(title = "主键 id")
    private Long id;

    @Schema(title = "问题 id")
    private Long problemId;

    @Schema(title = "输入")
    private String inputCase;

    @Schema(title = "输出")
    private String outputCase;

}
