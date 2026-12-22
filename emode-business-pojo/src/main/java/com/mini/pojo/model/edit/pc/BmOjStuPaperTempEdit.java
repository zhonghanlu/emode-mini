package com.mini.pojo.model.edit.pc;

import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/5/12 15:43
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjStuPaperTempEdit {

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "用户输入")
    private String input;

    @Schema(title = "问题类型")
    private ProblemType problemType;

    @Schema(title = "语言类型")
    private CourseType courseType;

}
