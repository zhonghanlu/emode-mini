package com.mini.pojo.model.request.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/4/18 14:43
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjOptionRequest {

    @NotBlank(message = "问题选项不可为空")
    @Schema(title = "问题选项：例如A、B、C；判断题型，值为yes,no")
    private String problemOption;

    @NotBlank(message = "问题选项内容不可为空")
    @Schema(title = "问题选项内容,选择为选择内容；判断题型,值为yes，no")
    private String problemOContent;

    @NotNull(message = "是否为答案不可为空")
    @Schema(title = "是否为答案")
    private Boolean isAnswer;
}
