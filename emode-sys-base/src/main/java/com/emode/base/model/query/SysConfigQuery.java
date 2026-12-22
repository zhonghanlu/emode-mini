package com.emode.base.model.query;

import com.emode.common.enums.str.YesOrNo;
import com.emode.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SysConfigQuery extends PageQuery {
    /**
     * 配置名称
     */
    @Parameter(description = "配置名称")
    private String configName;
    /**
     * 配置key
     */
    @Parameter(description = "配置key")
    private String configKey;
    /**
     * 状态 yes no
     */
    @Parameter(description = "状态 yes no")
    private YesOrNo configStatus;
}