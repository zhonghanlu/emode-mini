package com.emode.base.model.vo;

import com.emode.common.enums.str.UserType;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 在线用户信息
 *
 * @author zhl
 */
@Data
public class OnlineUserVo {

    /**
     * 会话 token 标识
     */
    @Schema(title = "会话 token 标识")
    private String tokenId;
    /**
     * 用户id
     */
    @Schema(title = "用户id")
    private Long userId;
    /**
     * 用户名
     */
    @Schema(title = "用户名")
    private String username;
    /**
     * 用户类型
     */
    @Schema(title = "用户类型")
    private UserType userType;
    /**
     * 登录时间
     */
    @Schema(title = "登录时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime loginTime;
    /**
     * 令牌剩余有效期（秒）
     */
    @Schema(title = "令牌剩余有效期（秒）")
    private Long timeoutSeconds;
}
