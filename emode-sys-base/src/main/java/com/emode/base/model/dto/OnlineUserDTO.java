package com.emode.base.model.dto;

import com.emode.common.enums.str.UserType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 在线用户信息
 *
 * @author zhl
 */
@Data
public class OnlineUserDTO {

    /**
     * 会话 token 标识
     */
    private String tokenId;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 用户名
     */
    private String username;
    /**
     * 用户类型
     */
    private UserType userType;
    /**
     * 登录时间
     */
    private LocalDateTime loginTime;
    /**
     * 令牌剩余有效期（秒）
     */
    private Long timeoutSeconds;
}
