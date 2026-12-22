package com.mini.pojo.model.vo.pc;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.ProblemType;
import com.mini.common.enums.str.SubmitStatus;
import com.mini.common.enums.str.SubmitType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/6/19 14:48
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjSubmitHistoryVo {

    @Schema(title = "提交id")
    private Long id;

    @Schema(title = "学生id")
    private Long stuId;

    @Schema(title = "学生姓名")
    private String stuName;

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "问题名称")
    private String problemName;

    @Schema(title = "问题类型")
    private ProblemType problemType;

    @Schema(title = "语种")
    private CourseType language;

    @Schema(title = "提交类型")
    private SubmitType submitType;

    @Schema(title = "状态")
    private SubmitStatus status;

    @Schema(title = "作答耗时")
    private Long optTime;

    @Schema(title = "占用内存")
    private Long optMemory;

    @Schema(title = "得分")
    private Integer score;

    @Schema(title = "问题分数")
    private Integer problemScore;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(name = "创建时间", type = "LocalDateTime")
    private LocalDateTime createTime;
}
