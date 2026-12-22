package com.mini.pojo.model.dto.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/29 14:12
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjCaseDTO {

    @Schema(title = "主键 id")
    private Long id;

    @Schema(title = "输入")
    private String inputCase;

    @Schema(title = "输出")
    private String outputCase;
}
