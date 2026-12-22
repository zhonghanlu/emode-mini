package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/6/18 9:20
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjProblemExplainVo {
    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "题解人")
    private String explainUsername;

    @Schema(title = "题解主体")
    private String explainContent;
}
