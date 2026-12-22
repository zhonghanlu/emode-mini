package com.mini.pojo.model.query.pc;

import com.mini.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/6/19 13:50
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjRankingPaperQuery extends PageQuery {

    @Parameter(description = "学生名称")
    private String stuName;
}
