package com.mini.pojo.model.request.pc;

import com.mini.common.enums.str.CourseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/5/9 15:06
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOJSubmitOperateRequest {

    @NotNull(message = "语种不能为空")
    @Schema(title = "语种")
    private CourseType language;

    @NotNull(message = "问题id不能为空")
    @Schema(title = "问题id")
    private Long problemId;

    @NotBlank(message = "用户代码输入不能为空")
    @Schema(title = "用户代码输入")
    private String codeInput;

    @NotNull(message = "用户作答耗时不可为空，单位/s")
    @Schema(title = "作答耗时")
    private Long optTime;
}
