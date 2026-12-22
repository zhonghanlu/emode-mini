package com.emode.gen.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * 代码生成请求
 */
@Data
public class GenConfigRequest {

    @NotEmpty(message = "表名不可为空")
    @Schema(title = "表名")
    private String tableName;

    @NotEmpty(message = "模块名不可为空")
    @Schema(title = "模块名，如 example")
    private String moduleName;

    @NotEmpty(message = "业务名不可为空")
    @Schema(title = "业务名（小驼峰），如 demoItem")
    private String businessName;

    @Schema(title = "类名（大驼峰），默认按业务名生成")
    private String className;

    @Schema(title = "领域层基础包名，默认 com.emode.<moduleName>.<businessName>")
    private String packageName;

    @Schema(title = "权限前缀，默认 <moduleName>:<businessName>")
    private String permissionPrefix;

    @Schema(title = "接口路径，默认 /<moduleName>/<business-kebab>")
    private String apiPath;

    @Schema(title = "作者")
    private String author;

    @Schema(title = "功能名称，默认取表注释")
    private String functionName;
}
