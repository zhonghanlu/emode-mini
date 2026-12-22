package com.emode.gen.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 生成代码文件 DTO
 */
@Data
public class GenCodeDTO {

    @Schema(title = "文件路径")
    private String filePath;

    @Schema(title = "文件名称")
    private String fileName;

    @Schema(title = "文件类型")
    private String fileType;

    @Schema(title = "文件内容")
    private String content;
}
