package com.mini.pojo.model.dto.pc;

import com.mini.common.enums.str.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/23 15:30
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjProblemPaperDTO {

    @Schema(title = "主键 id")
    private Long id;

    @Schema(title = "问题类型：单选：S_CHOICE；多选：M_CHOICE；判断：ESTIMATE；操作：OPERATION")
    private ProblemType problemType;

    @Schema(title = "问题描述")
    private String problemDescription;

    @Schema(title = "问题分值")
    private Integer problemScore;

    @Schema(title = "问题难易等级")
    private Integer problemLevel;
}
