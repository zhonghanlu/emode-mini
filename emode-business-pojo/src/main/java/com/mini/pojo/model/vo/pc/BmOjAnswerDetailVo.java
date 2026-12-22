package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/22 13:58
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjAnswerDetailVo {

    @Schema(title = "答案主键id")
    private Long answerId;

    @Schema(title = "答案")
    private String answerVal;

    @Schema(title = "答案选项id")
    private Long answerOptionId;

}
