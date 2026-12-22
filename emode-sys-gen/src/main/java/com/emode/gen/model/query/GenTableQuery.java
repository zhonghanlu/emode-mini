package com.emode.gen.model.query;

import com.emode.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 数据库表分页查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GenTableQuery extends PageQuery {

    @Parameter(description = "表名（模糊）")
    private String tableName;

    @Parameter(description = "表注释（模糊）")
    private String tableComment;
}
