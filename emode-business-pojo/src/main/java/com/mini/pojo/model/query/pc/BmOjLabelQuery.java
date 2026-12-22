package com.mini.pojo.model.query.pc;

import com.mini.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/21 16:16
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BmOjLabelQuery extends PageQuery {

    @Parameter(description = "分类id")
    private Long categoryId;

    @Parameter(description = "标签名称")
    private String labelName;

}
