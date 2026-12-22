package com.emode.example.demo.model.query;

import com.emode.common.enums.str.YesOrNo;
import com.emode.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 分页查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DemoItemQuery extends PageQuery {

    @Parameter(description = "名称（模糊）")
    private String name;

    @Parameter(description = "编码（模糊）")
    private String code;

    @Parameter(description = "状态")
    private YesOrNo status;
}
