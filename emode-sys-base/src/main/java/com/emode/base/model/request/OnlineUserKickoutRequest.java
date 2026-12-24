package com.emode.base.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 在线用户强退请求
 *
 * @author zhl
 */
@Data
public class OnlineUserKickoutRequest {

    /**
     * 会话 token 标识
     */
    @NotBlank(message = "会话标识不可为空")
    @Schema(title = "会话 token 标识")
    private String tokenId;
}
