package com.mini.pojo.model.edit.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhl
 * @create 2025/5/12 15:53
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjTestPaperTempEdit {

    @NotNull(message = "草稿主键id不能为空")
    @Schema(title = "草稿主键id")
    private Long id;

    @Schema(title = "唯一关联id 用户与作业的唯一关联键，便于同一个学生分配多套相同试卷区分")
    private Long onlyRelationId;

    @Schema(title = "试卷id")
    private Long paperId;

    @Schema(title = "试卷草稿")
    private List<BmOjStuPaperTempEdit> bmOjStuPaperTempEditList;

}
