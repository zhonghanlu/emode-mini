package com.emode.core.aop;

import com.emode.common.enums.str.MethodType;
import com.emode.common.enums.str.YesOrNo;

import java.time.LocalDateTime;

import com.emode.common.annotation.OptLog;
import com.emode.common.event.OptLogEvent;
import com.emode.common.utils.AddressByIpUtil;
import com.emode.common.utils.JsonUtils;
import com.emode.common.utils.LoginUtils;
import com.emode.common.utils.RequestIdUtils;
import com.emode.common.utils.SensitiveDataMaskUtil;
import com.emode.common.utils.http.ServletUtil;
import com.emode.common.utils.webmvc.IDGenerator;
import com.emode.common.utils.webmvc.Restful;
import eu.bitwalker.useragentutils.UserAgent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.HandlerMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * 操作日志记录处理
 *
 * @author zhl
 * 参考ruoyi-plus
 */
@Slf4j
@Order(3)
@Aspect
public class OptLogAspect implements Ordered {

    private final ApplicationEventPublisher eventPublisher;

    public OptLogAspect(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * 处理完请求后执行
     */
    @AfterReturning(pointcut = "@annotation(controllerLog)", returning = "jsonResult")
    public void doAfterReturning(JoinPoint joinPoint, OptLog controllerLog, Object jsonResult) {
        handleLog(joinPoint, controllerLog, null, jsonResult);
    }

    /**
     * 拦截异常操作
     */
    @AfterThrowing(value = "@annotation(controllerLog)", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, OptLog controllerLog, Exception e) {
        handleLog(joinPoint, controllerLog, e, null);
    }

    protected void handleLog(final JoinPoint joinPoint, OptLog controllerLog, final Exception e, Object jsonResult) {
        try {
            OptLogEvent optLogEvent = new OptLogEvent();
            HttpServletRequest request = ServletUtil.getRequest();
            UserAgent userAgent = UserAgent.parseUserAgentString(request.getHeader("User-Agent"));

            // 获取浏览器信息
            String browserName = userAgent.getBrowser().getName();
            // 获取系统信息
            String systemOs = userAgent.getOperatingSystem().getName();
            // 获取ip
            String clientIP = ServletUtil.getClientIP(request);
            // 获取地址信息
            String region = AddressByIpUtil.getIpPossessionByFile(clientIP);

            // 封装信息
            optLogEvent.setOptStatus(YesOrNo.YES);
            optLogEvent.setUsername(LoginUtils.getUsername());
            optLogEvent.setOptIp(clientIP);
            optLogEvent.setOptAddress(region);
            optLogEvent.setBrowser(browserName);
            optLogEvent.setSystemOs(systemOs);
            optLogEvent.setOptTime(LocalDateTime.now());
            optLogEvent.setOptUrl(request.getRequestURI());
            optLogEvent.setOptMethod(MethodType.get(request.getMethod()));

            // 填充请求参数
            setRequestValue(joinPoint, optLogEvent);

            // 处理全局唯一requestId
            optLogEvent.setRequestId(RequestIdUtils.getRequestId().toString());

            if (Objects.nonNull(e)) {
                optLogEvent.setOptStatus(YesOrNo.NO);
            }

            // 发布事件，由系统模块监听后落库
            eventPublisher.publishEvent(optLogEvent);
        } catch (Exception exp) {
            // 记录本地异常日志
            log.error("异常信息:{}", exp.getMessage());
            exp.printStackTrace();
        }
    }

    /**
     * 获取请求的参数，放到log中
     */
    private void setRequestValue(JoinPoint joinPoint, OptLogEvent optDTO) {
        String requestMethod = optDTO.getOptMethod().getStringValue();
        if (HttpMethod.PUT.name().equals(requestMethod) || HttpMethod.POST.name().equals(requestMethod)) {
            String params = argsArrayToString(joinPoint.getArgs());
            // 敏感字段脱敏后再截断入库，避免密码、手机号等进入操作日志
            String desensitizedParams = SensitiveDataMaskUtil.desensitizeJson(params);
            optDTO.setOptBody(StringUtils.substring(desensitizedParams, 0, 2000));
        } else {
            Map<?, ?> paramsMap = (Map<?, ?>) Objects.requireNonNull(ServletUtil.getRequest()).getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
            optDTO.setOptBody(StringUtils.substring(paramsMap.toString(), 0, 2000));
        }
    }

    /**
     * 参数拼装
     */
    private String argsArrayToString(Object[] paramsArray) {
        StringBuilder params = new StringBuilder();
        if (paramsArray != null) {
            for (Object o : paramsArray) {
                if (Objects.nonNull(o) && !isFilterObject(o)) {
                    try {
                        params.append(JsonUtils.toJsonString(o)).append(" ");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        return params.toString().trim();
    }

    /**
     * 判断是否需要过滤的对象。
     *
     * @param o 对象信息。
     * @return 如果是需要过滤的对象，则返回true；否则返回false。
     */
    @SuppressWarnings("rawtypes")
    public boolean isFilterObject(final Object o) {
        Class<?> clazz = o.getClass();
        if (clazz.isArray()) {
            return clazz.getComponentType().isAssignableFrom(MultipartFile.class);
        } else if (Collection.class.isAssignableFrom(clazz)) {
            Collection collection = (Collection) o;
            for (Object value : collection) {
                return value instanceof MultipartFile;
            }
        } else if (Map.class.isAssignableFrom(clazz)) {
            Map map = (Map) o;
            for (Object value : map.entrySet()) {
                Map.Entry entry = (Map.Entry) value;
                return entry.getValue() instanceof MultipartFile;
            }
        }
        return o instanceof MultipartFile || o instanceof HttpServletRequest || o instanceof HttpServletResponse
                || o instanceof BindingResult;
    }

    @Override
    public int getOrder() {
        return 3;
    }
}
