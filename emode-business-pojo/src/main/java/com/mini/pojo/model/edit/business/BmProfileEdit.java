package com.mini.pojo.model.edit.business;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/11/28 16:23
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmProfileEdit {

    @NotNull(message = "家长id不可为空")
    @Schema(title = "家长id")
    private Long patriarchId;

    @Schema(title = "用户头像id")
    private Long avatarId;

    @Schema(title = "用户头像url")
    private String avatarUrl;

    @Schema(title = "用户昵称")
    private String wxName;

}
