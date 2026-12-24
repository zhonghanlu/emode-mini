package com.emode.core.config.filter;

import com.emode.core.config.properties.XssProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * XSS 过滤器：对匹配路径的请求包装参数、请求头与 JSON 请求体。
 * 富文本等需要保留原始 HTML 的接口通过 xss.excludes 排除。
 *
 * @author zhl
 */
public class XssFilter implements Filter {

    private final XssProperties xssProperties;

    private final ObjectMapper objectMapper;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public XssFilter(XssProperties xssProperties, ObjectMapper objectMapper) {
        this.xssProperties = xssProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    public void init(FilterConfig filterConfig) {
        // 无需初始化
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!xssProperties.isEnabled()
                || !(request instanceof HttpServletRequest)
                || !(response instanceof HttpServletResponse)) {
            chain.doFilter(request, response);
            return;
        }
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());
        if (isExcluded(path)) {
            chain.doFilter(request, response);
            return;
        }
        chain.doFilter(new XssHttpServletRequestWrapper(httpRequest, objectMapper), response);
    }

    private boolean isExcluded(String path) {
        List<String> excludes = xssProperties.getExcludes();
        if (excludes == null || excludes.isEmpty()) {
            return false;
        }
        return excludes.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    @Override
    public void destroy() {
        // 无需销毁
    }
}
