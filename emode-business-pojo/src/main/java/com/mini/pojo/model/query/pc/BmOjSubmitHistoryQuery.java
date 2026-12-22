package com.mini.pojo.model.query.pc;

import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.SubmitStatus;
import com.mini.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/6/19 14:49
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjSubmitHistoryQuery extends PageQuery {

    @Parameter(description = "语种")
    private CourseType language;

    @Parameter(description = "提交状态")
    private SubmitStatus submitStatus;

    @Parameter(description = "试卷名称")
    private String paperName;

    @Parameter(description = "学生id", hidden = true)
    private Long stuId;

    @Parameter(description = "学生姓名", hidden = true)
    private String stuName;

}
