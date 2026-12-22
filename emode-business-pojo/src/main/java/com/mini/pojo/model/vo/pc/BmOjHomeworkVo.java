package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/6/18 14:19
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjHomeworkVo {

    @Schema(title = "课程id")
    private Long courseId;

    @Schema(title = "课程名称")
    private String courseName;

    @Schema(title = "作业id")
    private Long paperId;

    @Schema(title = "作业名称")
    private String testPaperName;

}
