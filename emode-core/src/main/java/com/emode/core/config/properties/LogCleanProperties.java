package com.emode.core.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 登录日志与操作日志保留策略。
 *
 * @author zhl
 */
@Data
@Component
@ConfigurationProperties(prefix = "log-clean")
public class LogCleanProperties {

    /**
     * 是否开启过期日志定时清理
     */
    private boolean enabled = true;

    /**
     * 日志保留天数，超过该天数的登录日志与操作日志会被删除
     */
    private int retentionDays = 180;
}
