package ${packageName}.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.emode.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
<#list columnImports as imp>
import ${imp};
</#list>

/**
 * ${tableComment}
 *
 * @author ${author}
 */
@Data
@TableName("${tableName}")
@Schema(description = "${tableComment}")
@EqualsAndHashCode(callSuper = true)
public class ${className} extends CommonEntity {

    /**
     * ${pkColumn.columnComment}
     */
    @Schema(title = "${pkColumn.columnComment}")
    @TableId
    private ${pkColumn.javaType} ${pkColumn.propertyName};
<#list columns as col>

    /**
     * ${col.columnComment}
     */
    @Schema(title = "${col.columnComment}")
    private ${col.javaType} ${col.propertyName};
</#list>
}
