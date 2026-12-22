package com.mini.pojo.model.dto.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/5/20 16:41
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjSubmitScoreDTO {

    @Schema(title = "唯一关联主键id：代表用户与此试卷唯一关联关系")
    private Long onlyRelationId;

    @Schema(title = "所得分数")
    private Integer score;

}
