package com.emode.example.demo.model.vo;

import com.emode.common.enums.str.YesOrNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 返回视图对象
 */
@Data
public class DemoItemVo {

    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "名称")
    private String name;

    @Schema(title = "编码")
    private String code;

    @Schema(title = "状态")
    private YesOrNo status;

    @Schema(title = "排序")
    private Integer sort;

    @Schema(title = "备注")
    private String remark;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;
}
