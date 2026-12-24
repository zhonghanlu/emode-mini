package com.emode.core.config;

import com.emode.core.config.filter.XssFilter;
import com.emode.core.config.properties.XssProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * XSS 过滤器注册。
 *
 * @author zhl
 */
@Configuration
public class XssConfig {

    private static final String DEFAULT_URL_PATTERN = "/*";

    @Bean
    public FilterRegistrationBean<XssFilter> xssFilterRegistration(XssProperties xssProperties,
                                                                   ObjectMapper objectMapper) {
        FilterRegistrationBean<XssFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new XssFilter(xssProperties, objectMapper));
        List<String> urlPatterns = xssProperties.getUrlPatterns();
        List<String> patterns = urlPatterns == null
                ? Collections.emptyList()
                : urlPatterns.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .collect(Collectors.toList());
        if (patterns.isEmpty()) {
            patterns = Collections.singletonList(DEFAULT_URL_PATTERN);
        }
        registration.setUrlPatterns(patterns);
        registration.setName("xssFilter");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        registration.setEnabled(xssProperties.isEnabled());
        return registration;
    }
}
