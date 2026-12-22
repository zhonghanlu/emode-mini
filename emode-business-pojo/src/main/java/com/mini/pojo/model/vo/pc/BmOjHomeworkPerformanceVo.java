package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/6/18 15:42
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjHomeworkPerformanceVo {

    @Schema(title = "排名")
    private Integer ranking;

    @Schema(title = "学生id")
    private Long studentId;

    @Schema(title = "学生名称")
    private String studentName;

    @Schema(title = "完成题数")
    private Long solve;

    @Schema(title = "总分")
    private Double totalScore;

    @Schema(title = "编程题总耗时(s)")
    private Long optTotalTime;

    @Schema(title = "题目完成情况")
    private List<BmOjOptFinishVo> bmOjOptFinishVoList;
}
