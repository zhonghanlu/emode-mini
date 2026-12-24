package com.emode.core.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 跨域配置属性。
 * 默认不开放任何跨域来源（同源部署无需跨域），需要跨域时通过白名单显式配置。
 *
 * @author zhl
 */
@Data
@Component
@ConfigurationProperties(prefix = "security.cors")
public class CorsProperties {

    /**
     * 允许跨域的来源白名单，支持 Ant 风格模式（如 http://localhost:*）
     */
    private List<String> allowedOrigins = new ArrayList<>();

    /**
     * 允许的请求方法
     */
    private List<String> allowedMethods = Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS");

    /**
     * 允许的请求头
     */
    private List<String> allowedHeaders = Arrays.asList(
            "Authorization", "Content-Type", "X-Requested-With", "Accept", "Origin", "Cache-Control");

    /**
     * 允许浏览器访问的响应头
     */
    private List<String> exposedHeaders = Arrays.asList("Content-Disposition");

    /**
     * 是否允许携带凭证
     */
    private boolean allowCredentials = true;

    /**
     * 预检结果缓存秒数
     */
    private long maxAge = 1800L;
}
