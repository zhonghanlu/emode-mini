package com.emode.example.demo.model.request;

import com.emode.common.enums.str.YesOrNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * 新增请求
 */
@Data
public class DemoItemRequest {

    @NotEmpty(message = "名称不可为空")
    @Schema(title = "名称")
    private String name;

    @NotEmpty(message = "编码不可为空")
    @Schema(title = "编码")
    private String code;

    @NotNull(message = "状态不可为空")
    @Schema(title = "状态 yes no")
    private YesOrNo status;

    @Schema(title = "排序")
    private Integer sort;

    @Schema(title = "备注")
    private String remark;
}
