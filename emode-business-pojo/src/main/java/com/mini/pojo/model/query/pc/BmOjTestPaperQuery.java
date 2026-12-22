package com.mini.pojo.model.query.pc;

import com.mini.common.enums.str.TestPaperType;
import com.mini.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/23 13:59
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjTestPaperQuery extends PageQuery {

    @Parameter(description = "试卷id", hidden = true)
    private Long tpId;

    @Parameter(description = "试卷名称")
    private String testPaperName;

    @Parameter(description = "系统评定、他评")
    private TestPaperType tpType;

    @Schema(title = "试卷类型")
    private Long tpCategoryId;

    @Parameter(description = "标签idList")
    private List<Long> labelIdList;
}
