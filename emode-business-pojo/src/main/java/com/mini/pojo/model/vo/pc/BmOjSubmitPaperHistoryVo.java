package com.mini.pojo.model.vo.pc;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mini.common.enums.str.TestPaperType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/9/5 16:44
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjSubmitPaperHistoryVo {

    @Schema(title = "唯一关联id")
    private Long onlyRelationId;

    @Schema(title = "试卷id")
    private Long paperId;

    @Schema(title = "学生Id")
    private Long stuId;

    @Schema(title = "学生姓名")
    private String stuName;

    @Schema(title = "试卷名称")
    private String testPaperName;

    @Schema(title = "系统评定、他评")
    private TestPaperType tpType;

    @Schema(title = "总得分")
    private Integer totalScore;

    @Schema(title = "总分")
    private Integer totalProblemScore;

    @Schema(title = "总耗时")
    private Long optTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "提交时间")
    private LocalDateTime createTime;
}
