package com.mini.pojo.model.dto.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author zhl
 * @create 2025/11/24 14:09
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class BmOjSubmitFinishCountDTO {

    @Schema(title = "作业关联唯一id")
    private Long onlyRelationId;

    @Schema(title = "作业完成量")
    private int problemCountFinish;

}
