package ${packageName}.model.edit;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
<#list columnImports as imp>
import ${imp};
</#list>

import javax.validation.constraints.NotNull;

/**
 * ${functionName}修改请求
 *
 * @author ${author}
 */
@Data
public class ${className}Edit {

    @NotNull(message = "主键不可为空")
    @Schema(title = "${pkColumn.columnComment}")
    private ${pkColumn.javaType} ${pkColumn.propertyName};
<#list columns as col>
<#if !col.blob>

    @Schema(title = "${col.columnComment}")
    private ${col.javaType} ${col.propertyName};
</#if>
</#list>
}
