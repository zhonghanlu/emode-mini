package com.mini.pojo.model.vo.pc;

import com.mini.common.enums.str.CourseFileType;
import com.mini.common.enums.str.CourseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/12/12 13:38
 * @description: 课堂讲义与作业
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjHandoutHomeworkVo {

    @Schema(title = "文件id")
    private Long fileId;

    @Schema(title = "文件url")
    private String fileUrl;

    @Schema(title = "文件类型")
    private CourseFileType fileType;

    @Schema(title = "课程类型")
    private CourseType courseType;

    @Schema(title = "课程名称")
    private String courseName;

    @Schema(title = "班级名称")
    private String classGradeName;

}
