package com.emode.core.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 登录安全配置：登录失败次数阈值与锁定时长。
 *
 * @author zhl
 */
@Data
@Component
@ConfigurationProperties(prefix = "security.login")
public class LoginSecurityProperties {

    /**
     * 连续登录失败达到该次数后锁定账号
     */
    private int maxFailCount = 5;

    /**
     * 锁定持续时长（分钟），同时也是失败计数窗口
     */
    private int lockMinutes = 15;
}
