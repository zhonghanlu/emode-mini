package com.mini.pojo.model.dto.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/6/18 9:03
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjProblemExplainDTO {

    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "题解人id")
    private Long explainId;

    @Schema(title = "题解人")
    private String explainUsername;

    @Schema(title = "题解题目id")
    private Long explainProblemId;

    @Schema(title = "题解主体")
    private String explainContent;

}
