package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/6/19 13:49
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjRankingPaperVo {

    @Schema(title = "学生名称")
    private String stuName;

    @Schema(title = "提交数量")
    private Long submitCount;

    @Schema(title = "回答题目数量")
    private Long problemCount;

    @Schema(title = "正确题目数量")
    private Long rightCount;

    @Schema(title = "错误题目数量")
    private Long wrongCount;

    @Schema(title = "正确率")
    private Double acRate;

}
