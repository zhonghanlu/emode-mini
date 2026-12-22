package com.mini.pojo.model.dto.pc;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.SubmitStatus;
import com.mini.common.enums.str.SubmitType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/4/27 14:58
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjSubmitDTO {

    @Schema(title = "主键 id")
    private Long id;

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "学生id")
    private Long stuId;

    @Schema(title = "状态")
    private SubmitStatus status;

    @Schema(title = "唯一关联id，用户与试卷的单次id")
    private Long onlyRelationId;

    @Schema(title = "试卷id")
    private Long paperId;

    @Schema(title = "提交类型")
    private SubmitType submitType;

    @Schema(title = "作答耗时")
    private Long optTime;

    @Schema(title = "作答内存")
    private Long optMemory;

    @Schema(title = "得分")
    private Integer score;

    @Schema(title = "代码输入")
    private String codeInput;

    @Schema(title = "代码输出")
    private String codeOutput;

    @Schema(title = "语种")
    private CourseType language;

    /**
     * 创建时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(name = "创建时间", type = "LocalDateTime")
    private LocalDateTime createTime;
}
