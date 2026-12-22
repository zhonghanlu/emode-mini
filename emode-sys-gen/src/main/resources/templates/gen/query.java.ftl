package ${packageName}.model.query;

import com.emode.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;
<#list columnImports as imp>
import ${imp};
</#list>

/**
 * ${functionName}分页查询条件
 *
 * @author ${author}
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ${className}Query extends PageQuery {
<#list queryColumns as col>

    @Parameter(description = "${col.columnComment}<#if col.string>（模糊）</#if>")
    private ${col.javaType} ${col.propertyName};
</#list>
}
