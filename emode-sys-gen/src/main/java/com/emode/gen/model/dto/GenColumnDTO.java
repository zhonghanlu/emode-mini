package com.emode.gen.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 数据库表字段信息 DTO
 */
@Data
public class GenColumnDTO {

    @Schema(title = "字段名")
    private String columnName;

    @Schema(title = "字段注释")
    private String columnComment;

    @Schema(title = "字段类型")
    private String columnType;

    @Schema(title = "数据类型")
    private String dataType;

    @Schema(title = "主键标识 PRI")
    private String columnKey;

    @Schema(title = "是否允许为空 YES/NO")
    private String isNullable;

    @Schema(title = "默认值")
    private String columnDefault;

    @Schema(title = "额外信息")
    private String extra;

    @Schema(title = "字段顺序")
    private Integer ordinalPosition;

    @Schema(title = "字符最大长度")
    private Long characterMaximumLength;

    @Schema(title = "数值精度")
    private Integer numericPrecision;

    @Schema(title = "数值小数位")
    private Integer numericScale;
}
