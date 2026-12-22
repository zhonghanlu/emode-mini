package com.mini.pojo.model.query.pc;

import com.mini.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/6/18 14:22
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BmOjHomeworkBackQuery extends PageQuery {

    @Parameter(description = "课程名称")
    private String courseName;

    @Parameter(description = "试卷名称")
    private String paperName;

}
