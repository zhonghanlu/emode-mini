package com.mini.pojo.model.vo.business;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/6/20 15:42
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmPullNewSelfItemVo {

    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "被拉新人id")
    private Long newPatriarchId;

    @Schema(title = "被拉新人姓名")
    private String newPatriarchName;

    @Schema(title = "被拉新人头像Url")
    private String avatarUrl;

    @Schema(title = "奖励")
    private Integer reward;

}
