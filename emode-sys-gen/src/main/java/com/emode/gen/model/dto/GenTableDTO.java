package com.emode.gen.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据库表信息 DTO
 */
@Data
public class GenTableDTO {

    @Schema(title = "表名")
    private String tableName;

    @Schema(title = "表注释")
    private String tableComment;

    @Schema(title = "存储引擎")
    private String engine;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}
