package com.emode.example.demo.model.edit;

import com.emode.common.enums.str.YesOrNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 修改请求
 */
@Data
public class DemoItemEdit {

    @NotNull(message = "主键id不可为空")
    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "名称")
    private String name;

    @Schema(title = "编码")
    private String code;

    @Schema(title = "状态 yes no")
    private YesOrNo status;

    @Schema(title = "排序")
    private Integer sort;

    @Schema(title = "备注")
    private String remark;
}
