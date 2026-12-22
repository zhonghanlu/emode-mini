package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/22 13:18
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjLabelSimpleVo {

    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "标签名称")
    private String labelName;

}
