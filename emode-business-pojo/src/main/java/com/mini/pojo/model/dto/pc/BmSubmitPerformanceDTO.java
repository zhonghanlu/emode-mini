package com.mini.pojo.model.dto.pc;

import com.mini.common.enums.str.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/6/18 16:52
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmSubmitPerformanceDTO {

    @Schema(title = "唯一关联id")
    private Long onlyRelationId;

    @Schema(title = "学生id")
    private Long stuId;

    @Schema(title = "题目id")
    private Long problemId;

    @Schema(title = "题目编号")
    private Long problemNo;

    @Schema(title = "提交时间(s)")
    private Long optTime;

    @Schema(title = "提交状态")
    private String status;

    @Schema(title = "得分")
    private Integer singleScore;

    @Schema(title = "单题排名")
    private int singleRanking;

    @Schema(title = "问题类型：单选：S_CHOICE；多选：M_CHOICE；判断：ESTIMATE；操作：OPERATION")
    private ProblemType problemType;

}
