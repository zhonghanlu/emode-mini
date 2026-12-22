package com.emode.gen.model.dto;

import lombok.Data;

/**
 * 代码生成配置 DTO
 */
@Data
public class GenConfigDTO {

    /**
     * 表名
     */
    private String tableName;

    /**
     * 模块名，同时作为后端包名与前端目录名
     */
    private String moduleName;

    /**
     * 业务名（小驼峰）
     */
    private String businessName;

    /**
     * 类名（大驼峰）
     */
    private String className;

    /**
     * 领域层基础包名
     */
    private String packageName;

    /**
     * 权限前缀
     */
    private String permissionPrefix;

    /**
     * 接口路径
     */
    private String apiPath;

    /**
     * 作者
     */
    private String author;

    /**
     * 功能名称
     */
    private String functionName;
}
