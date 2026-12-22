package ${packageName}.model.dto;

import lombok.Data;
<#list dtoImports as imp>
import ${imp};
</#list>

/**
 * ${functionName} DTO
 *
 * @author ${author}
 */
@Data
public class ${className}DTO {

    private ${pkColumn.javaType} ${pkColumn.propertyName};
<#list columns as col>

    private ${col.javaType} ${col.propertyName};
</#list>

    private LocalDateTime createTime;
}
