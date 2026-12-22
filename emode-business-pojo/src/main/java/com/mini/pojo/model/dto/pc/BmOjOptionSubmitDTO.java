package com.mini.pojo.model.dto.pc;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mini.common.enums.str.SubmitType;
import com.mini.common.enums.str.YesOrNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/5/9 15:19
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjOptionSubmitDTO {

    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "学生id")
    private Long stuId;

    @Schema(title = "作答状态 yes no 对与错")
    private YesOrNo answerStatus;

    @Schema(title = "唯一关联id，用户与试卷的单次id")
    private Long onlyRelationId;

    @Schema(title = "试卷id")
    private Long paperId;

    @Schema(title = "提交类型")
    private SubmitType submitType;

    @Schema(title = "用户输入")
    private String optionInput;

    @Schema(title = "问题答案")
    private String optionAnswer;

    @Schema(title = "得分")
    private Integer score;

    /**
     * 创建时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "创建时间", type = "LocalDateTime")
    private LocalDateTime createTime;

}
