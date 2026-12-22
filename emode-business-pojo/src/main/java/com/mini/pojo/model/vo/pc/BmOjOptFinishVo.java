package com.mini.pojo.model.vo.pc;

import com.mini.common.enums.str.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/6/18 15:51
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjOptFinishVo {

    @Schema(title = "题目编号")
    private Long problemNo;

    @Schema(title = "完成时间(s)")
    private Long optTime;

    @Schema(title = "问题类型：单选：S_CHOICE；多选：M_CHOICE；判断：ESTIMATE；操作：OPERATION")
    private ProblemType problemType;

    @Schema(title = "是否提交：yes提交 no未提交")
    private String status;

    @Schema(title = "得分")
    private Integer singleScore;

    @Schema(title = "单题排名")
    private Integer singleRanking;

}
