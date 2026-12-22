package com.mini.pojo.model.query.pc;

import com.mini.common.enums.str.ProblemType;
import com.mini.common.enums.str.YesOrNo;
import com.mini.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/18 11:11
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BmOjProblemQuery extends PageQuery {

    @Schema(title = "问题编号")
    private Long problemNo;

    @Schema(title = "题目状态")
    private YesOrNo problemStatus;

    @Parameter(description = "分类id")
    private Long categoryId;

    @Parameter(description = "标签idList")
    private List<Long> labelIdList;

    @Parameter(description = "问题类型：单选：S_CHOICE；多选：M_CHOICE；判断：ESTIMATE；操作：OPERATION")
    private ProblemType problemType;

    @Parameter(description = "问题描述")
    private String problemDescription;

    @Parameter(description = "问题难易等级")
    private Integer problemLevel;

}
