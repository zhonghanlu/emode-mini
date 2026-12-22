package com.mini.pojo.model.request.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/22 16:40
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjCaseDetailRequest {

    @Schema(title = "问题 id")
    private Long problemId;

    @Schema(title = "输入")
    private String inputCase;

    @Schema(title = "输出")
    private String outputCase;

}
