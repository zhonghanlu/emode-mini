package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/22 14:11
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjCaseDetailVo {

    @Schema(title = "用例主键 id")
    private Long caseId;

    @Schema(title = "输入")
    private String inputCase;

    @Schema(title = "输出")
    private String outputCase;

}
