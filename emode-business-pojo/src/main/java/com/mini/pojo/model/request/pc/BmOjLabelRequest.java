package com.mini.pojo.model.request.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/4/21 16:17
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjLabelRequest {

    @NotNull(message = "分类id不能为空")
    @Schema(title = "分类id")
    private Long categoryId;

    @Schema(title = "分类名称")
    private String categoryName;

    @NotBlank(message = "标签名称不能为空")
    @Schema(title = "标签名称")
    private String labelName;

}
