package com.mini.pojo.model.request.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * @author zhl
 * @create 2025/4/18 15:46
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjCaseRequest {

    @NotBlank(message = "输入不可为空")
    @Schema(title = "输入")
    private String inputCase;

    @NotBlank(message = "输出不可为空")
    @Schema(title = "输出")
    private String outputCase;

}
