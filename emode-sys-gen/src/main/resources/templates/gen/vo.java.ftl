package ${packageName}.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
<#list dtoImports as imp>
import ${imp};
</#list>

/**
 * ${functionName}返回视图对象
 *
 * @author ${author}
 */
@Data
public class ${className}Vo {

    @Schema(title = "${pkColumn.columnComment}")
    private ${pkColumn.javaType} ${pkColumn.propertyName};
<#list columns as col>

    @Schema(title = "${col.columnComment}")
    private ${col.javaType} ${col.propertyName};
</#list>

    @Schema(title = "创建时间")
    private LocalDateTime createTime;
}
