package ${packageName}.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
<#list columnImports as imp>
import ${imp};
</#list>

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * ${functionName}新增请求
 *
 * @author ${author}
 */
@Data
public class ${className}Request {
<#list columns as col>
<#if !col.blob>

<#if col.required>
<#if col.string>
    @NotEmpty(message = "${col.columnComment}不可为空")
<#else>
    @NotNull(message = "${col.columnComment}不可为空")
</#if>
</#if>
    @Schema(title = "${col.columnComment}")
    private ${col.javaType} ${col.propertyName};
</#if>
</#list>
}
