package com.mini.pojo.model.dto.pc;

import com.mini.common.enums.str.CourseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/29 13:55
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjLanguageDTO {

    @Schema(title = "主键 id")
    private Long id;

    @Schema(title = "语言名称")
    private CourseType language;

    @Schema(title = "编译请求参数")
    private String compileArgs;

    @Schema(title = "运行请求参数")
    private String runArgs;

    @Schema(title = "编译环境")
    private String compileEnv;

    @Schema(title = "运行环境")
    private String runEnv;

    @Schema(title = "编译输入文件名")
    private String compileCopyIn;

    @Schema(title = "运行输入文件名")
    private String runCopyIn;

    @Schema(title = "缓存名")
    private String copyOutCached;

    @Schema(title = "默认模板")
    private String template;

    @Schema(title = "排序")
    private Integer sort;

}
