package com.mini.pojo.model.dto.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/29 14:53
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjAnswerDTO {

    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "答案")
    private String answerVal;

    @Schema(title = "答案选项id")
    private Long answerOptionId;

}
