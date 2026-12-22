package com.mini.pojo.model.request.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/4/24 10:59
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjTpItemRequest {

    @NotNull(message = "试卷id不可为空")
    @Schema(title = "试卷ID")
    private Long paperId;

    @NotNull(message = "新增问题id不可为空")
    @Schema(title = "问题ID")
    private Long problemId;
}
