package com.mini.pojo.entity.pc;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mini.common.enums.str.CourseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 语言参数配置表
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Schema(description = "语言参数配置表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("bm_oj_language")
public class BmOjLanguage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键 id")
    @TableId(value = "id")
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
