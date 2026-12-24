package com.emode.core.aop;

import com.emode.common.annotation.RateLimiter;
import com.emode.common.enums.LimitType;
import com.emode.common.exception.service.EModeServiceException;
import com.emode.common.utils.bean.SpringBean;
import com.emode.common.utils.http.ServletUtil;
import com.emode.common.utils.redis.RedisUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.mock.web.MockHttpServletRequest;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.when;

/**
 * 接口限流切面测试
 */
class RateLimiterAspectTest {

    private final RateLimiterAspect rateLimiterAspect = new RateLimiterAspect();

    @BeforeAll
    static void initRedisClient() throws Exception {
        // 初始化 RedisUtils 的静态 RedissonClient，避免单元测试依赖 Spring 容器
        ConfigurableListableBeanFactory beanFactory = mock(ConfigurableListableBeanFactory.class);
        when(beanFactory.getBean(RedissonClient.class)).thenReturn(mock(RedissonClient.class));
        Field beanFactoryField = SpringBean.class.getDeclaredField("beanFactory");
        beanFactoryField.setAccessible(true);
        beanFactoryField.set(null, beanFactory);
    }

    @Test
    @DisplayName("令牌充足时正常放行")
    void shouldPassWhenPermitAcquired() throws Exception {
        Method method = LimitFixture.class.getDeclaredMethod("defaultLimit");
        RateLimiter rateLimiter = method.getAnnotation(RateLimiter.class);
        String expectedKey = "test:limit:" + LimitFixture.class.getName() + "-defaultLimit";

        try (MockedStatic<RedisUtils> redisUtilsMock = mockStatic(RedisUtils.class)) {
            redisUtilsMock.when(() -> RedisUtils.rateLimiter(
                    eq(expectedKey), eq(RateType.OVERALL), eq(2), eq(60))).thenReturn(1L);

            rateLimiterAspect.doBefore(buildJoinPoint(method), rateLimiter);

            redisUtilsMock.verify(() -> RedisUtils.rateLimiter(
                    eq(expectedKey), eq(RateType.OVERALL), eq(2), eq(60)));
        }
    }

    @Test
    @DisplayName("令牌耗尽时抛出限流异常")
    void shouldRejectWhenPermitExhausted() throws Exception {
        Method method = LimitFixture.class.getDeclaredMethod("defaultLimit");
        RateLimiter rateLimiter = method.getAnnotation(RateLimiter.class);

        try (MockedStatic<RedisUtils> redisUtilsMock = mockStatic(RedisUtils.class)) {
            redisUtilsMock.when(() -> RedisUtils.rateLimiter(
                    anyString(), any(RateType.class), anyInt(), anyInt())).thenReturn(-1L);

            assertThatThrownBy(() -> rateLimiterAspect.doBefore(buildJoinPoint(method), rateLimiter))
                    .isInstanceOf(EModeServiceException.class)
                    .hasMessage("访问过于频繁，请稍候再试");
        }
    }

    @Test
    @DisplayName("Redis 异常转换为限流异常提示")
    void shouldWrapRedisException() throws Exception {
        Method method = LimitFixture.class.getDeclaredMethod("defaultLimit");
        RateLimiter rateLimiter = method.getAnnotation(RateLimiter.class);

        try (MockedStatic<RedisUtils> redisUtilsMock = mockStatic(RedisUtils.class)) {
            redisUtilsMock.when(() -> RedisUtils.rateLimiter(
                    anyString(), any(RateType.class), anyInt(), anyInt()))
                    .thenThrow(new IllegalStateException("redis unavailable"));

            assertThatThrownBy(() -> rateLimiterAspect.doBefore(buildJoinPoint(method), rateLimiter))
                    .isInstanceOf(EModeServiceException.class)
                    .hasMessage("服务器限流异常，请稍候再试");
        }
    }

    @Test
    @DisplayName("按 IP 限流时 key 追加客户端 IP")
    void shouldAppendClientIpForIpLimitType() throws Exception {
        Method method = LimitFixture.class.getDeclaredMethod("ipLimit");
        RateLimiter rateLimiter = method.getAnnotation(RateLimiter.class);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("10.20.30.40");

        try (MockedStatic<ServletUtil> servletUtilMock = mockStatic(ServletUtil.class, CALLS_REAL_METHODS)) {
            servletUtilMock.when(ServletUtil::getRequest).thenReturn(request);

            String combineKey = rateLimiterAspect.getCombineKey(rateLimiter, buildJoinPoint(method));

            assertThat(combineKey).isEqualTo(
                    "test:limit:10.20.30.40-" + LimitFixture.class.getName() + "-ipLimit");
        }
    }

    private JoinPoint buildJoinPoint(Method method) {
        MethodSignature signature = mock(MethodSignature.class);
        when(signature.getMethod()).thenReturn(method);
        JoinPoint joinPoint = mock(JoinPoint.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        return joinPoint;
    }

    private static class LimitFixture {

        @RateLimiter(key = "test:limit:", time = 60, count = 2, limitType = LimitType.DEFAULT)
        private void defaultLimit() {
        }

        @RateLimiter(key = "test:limit:", time = 60, count = 2, limitType = LimitType.IP)
        private void ipLimit() {
        }
    }
}
