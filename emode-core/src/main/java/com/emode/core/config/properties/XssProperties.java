package com.emode.core.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhl
 * xss过滤 配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "xss")
public class XssProperties {

    /**
     * 过滤开关
     */
    private boolean enabled = true;

    /**
     * 排除链接（支持 Ant 风格，多个用逗号分隔）
     */
    private List<String> excludes = new ArrayList<>();

    /**
     * 匹配链接（Servlet URL 模式，多个用逗号分隔，默认全部接口）
     */
    private List<String> urlPatterns = new ArrayList<>();
}
