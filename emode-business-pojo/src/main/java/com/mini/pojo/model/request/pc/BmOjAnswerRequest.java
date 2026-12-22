package com.mini.pojo.model.request.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/22 16:17
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjAnswerRequest {

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "答案")
    private String answerVal;

    @Schema(title = "答案选项id")
    private Long answerOptionId;

}
