package com.mini.pojo.model.vo.operate;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/7/30 17:23
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjHomeworkHomeVo {

    @Schema(title = "分配的课程ID")
    private Long courseId;

    @Schema(title = "分配的作业ID")
    private Long paperId;

    @Schema(title = "分配时间")
    private LocalDateTime createTime;

    @Schema(title = "分配试卷图片")
    private String picUrl;

    @Schema(title = "分配试卷名称")
    private String testPaperName;

}
