package com.mini.pojo.model.query.pc;

import com.mini.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/21 14:48
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BmOjCategoryQuery extends PageQuery {

    @Parameter(description = "分类名称")
    private String categoryName;
}
