package com.emode.plugin.ai.security;

import com.emode.common.utils.http.IPUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * IP黑名单过滤器
 *
 * @author zhl
 */
@Slf4j
@Component
@Order(-101) // 确保在其他过滤器之前执行
public class IpBlackListFilter implements Filter {

    @Resource
    private IpBlackListService ipBlackListService;

    private static final String TARGET_PATHS = "/plugin/ai/chat";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String ip = IPUtils.getClientIp(httpRequest);
        String requestURI = httpRequest.getRequestURI();

        // 检查是否为特定的异常请求路径
        boolean isTargetPath = TARGET_PATHS.equals(requestURI);

        // 仅对目标路径进行黑名单检查
        if (isTargetPath) {

            // 检查IP是否在黑名单中
            if (ipBlackListService.isIpBlocked(ip)) {
                log.warn("Blocked request from blacklisted IP: {}, URI: {}", ip, requestURI);
                setCorsHeaders(httpResponse);
                httpResponse.setStatus(HttpStatus.FORBIDDEN.value());
                httpResponse.getWriter().write("Forbidden: IP blocked");
                return;
            }

            boolean shouldBlock = ipBlackListService.checkAndRecordRequest(ip);
            if (shouldBlock) {
                log.warn("IP {} blocked due to excessive requests to {}", ip, requestURI);
                setCorsHeaders(httpResponse);
                httpResponse.setStatus(HttpStatus.FORBIDDEN.value());
                httpResponse.getWriter().write("Forbidden: Too many requests");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    // 提取CORS头设置方法
    private void setCorsHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Max-Age", "3600");
        response.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type");
    }
}
