package com.mini.pojo.model.dto.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2026/1/16 13:53
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOJSubmitAnsweredDTO {

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "是否争取")
    private Boolean isAnswered;

}
