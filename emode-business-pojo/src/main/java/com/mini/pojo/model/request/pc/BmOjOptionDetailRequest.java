package com.mini.pojo.model.request.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/4/22 16:14
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjOptionDetailRequest {

    @NotNull(message = "问题id不可为空")
    @Schema(title = "问题id")
    private Long problemId;

    @NotBlank(message = "问题选项不可为空")
    @Schema(title = "问题选项：例如A、B、C；判断为yes,no")
    private String problemOption;

    @NotBlank(message = "问题选项内容不可为空")
    @Schema(title = "问题选项内容,选择为选择内容，判断值为yes，no")
    private String problemOContent;

}
