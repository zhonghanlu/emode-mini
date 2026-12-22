package com.mini.pojo.model.request.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhl
 * @create 2025/4/23 13:59
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjTestPaperSubmitRequest {

    @NotNull(message = "唯一关联id不能为空")
    @Schema(title = "唯一关联id 用户与作业的唯一关联键，便于同一个学生分配多套相同试卷区分")
    private Long onlyRelationId;

    @NotNull(message = "试卷id不能为空")
    @Schema(title = "试卷id")
    private Long paperId;

    @Schema(title = "选项输入")
    private List<BmSimpleRequest> bmSimpleInputList;

    @Schema(title = "编程输入")
    private List<BmOJSubmitOperateRequest> bmOJSubmitOperateRequestList;
}
