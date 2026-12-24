package com.emode.core.aop;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.config.SaTokenConfig;
import com.emode.common.annotation.RepeatSubmit;
import com.emode.common.constant.RedisConstant;
import com.emode.common.exception.service.EModeServiceException;
import com.emode.common.utils.bean.SpringBean;
import com.emode.common.utils.http.ServletUtil;
import com.emode.common.utils.redis.RedisUtils;
import com.emode.common.utils.webmvc.Restful;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.mock.web.MockHttpServletRequest;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

/**
 * 防重复提交切面测试
 */
class RepeatSubmitAspectTest {

    private final RepeatSubmitAspect repeatSubmitAspect = new RepeatSubmitAspect();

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
    @DisplayName("首次提交放行并按请求地址与参数缓存防重 key")
    void shouldAllowFirstSubmitAndCacheKey() throws Exception {
        Method method = SubmitFixture.class.getDeclaredMethod("submit");
        RepeatSubmit repeatSubmit = method.getAnnotation(RepeatSubmit.class);
        MockHttpServletRequest request = buildRequest();

        try (MockedStatic<SaManager> saManagerMock = mockStatic(SaManager.class);
             MockedStatic<ServletUtil> servletUtilMock = mockStatic(ServletUtil.class);
             MockedStatic<RedisUtils> redisUtilsMock = mockStatic(RedisUtils.class)) {
            saManagerMock.when(SaManager::getConfig).thenReturn(buildSaTokenConfig());
            servletUtilMock.when(ServletUtil::getRequest).thenReturn(request);
            redisUtilsMock.when(() -> RedisUtils.setObjectIfAbsent(anyString(), anyString(), any(Duration.class)))
                    .thenReturn(true);

            repeatSubmitAspect.doBefore(buildJoinPoint(method), repeatSubmit);

            ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
            redisUtilsMock.verify(() -> RedisUtils.setObjectIfAbsent(
                    keyCaptor.capture(), eq(""), eq(Duration.ofSeconds(5))));
            assertThat(keyCaptor.getValue()).startsWith(RedisConstant.REPEAT_SUBMIT_KEY + "/sys-user/add");
        }
    }

    @Test
    @DisplayName("重复提交抛出业务异常")
    void shouldRejectDuplicateSubmit() throws Exception {
        Method method = SubmitFixture.class.getDeclaredMethod("submit");
        RepeatSubmit repeatSubmit = method.getAnnotation(RepeatSubmit.class);

        try (MockedStatic<SaManager> saManagerMock = mockStatic(SaManager.class);
             MockedStatic<ServletUtil> servletUtilMock = mockStatic(ServletUtil.class);
             MockedStatic<RedisUtils> redisUtilsMock = mockStatic(RedisUtils.class)) {
            saManagerMock.when(SaManager::getConfig).thenReturn(buildSaTokenConfig());
            servletUtilMock.when(ServletUtil::getRequest).thenReturn(buildRequest());
            redisUtilsMock.when(() -> RedisUtils.setObjectIfAbsent(anyString(), anyString(), any(Duration.class)))
                    .thenReturn(false);

            assertThatThrownBy(() -> repeatSubmitAspect.doBefore(buildJoinPoint(method), repeatSubmit))
                    .isInstanceOf(EModeServiceException.class)
                    .hasMessage("请勿重复提交");
        }
    }

    @Test
    @DisplayName("防重间隔小于 1 秒时拒绝执行")
    void shouldRejectIntervalLessThanOneSecond() throws Exception {
        Method method = SubmitFixture.class.getDeclaredMethod("fastSubmit");
        RepeatSubmit repeatSubmit = method.getAnnotation(RepeatSubmit.class);

        assertThatThrownBy(() -> repeatSubmitAspect.doBefore(buildJoinPoint(method), repeatSubmit))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("重复提交间隔时间不能小于'1'秒");
    }

    @Test
    @DisplayName("成功响应保留防重 key，失败响应释放防重 key")
    void shouldReleaseKeyOnlyWhenResponseFailed() throws Exception {
        Method method = SubmitFixture.class.getDeclaredMethod("submit");
        RepeatSubmit repeatSubmit = method.getAnnotation(RepeatSubmit.class);
        JoinPoint joinPoint = buildJoinPoint(method);

        try (MockedStatic<SaManager> saManagerMock = mockStatic(SaManager.class);
             MockedStatic<ServletUtil> servletUtilMock = mockStatic(ServletUtil.class);
             MockedStatic<RedisUtils> redisUtilsMock = mockStatic(RedisUtils.class)) {
            saManagerMock.when(SaManager::getConfig).thenReturn(buildSaTokenConfig());
            servletUtilMock.when(ServletUtil::getRequest).thenReturn(buildRequest());
            redisUtilsMock.when(() -> RedisUtils.setObjectIfAbsent(anyString(), anyString(), any(Duration.class)))
                    .thenReturn(true);
            ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);

            repeatSubmitAspect.doBefore(joinPoint, repeatSubmit);
            redisUtilsMock.verify(() -> RedisUtils.setObjectIfAbsent(
                    keyCaptor.capture(), eq(""), eq(Duration.ofSeconds(5))));
            repeatSubmitAspect.doAfterReturning(joinPoint, repeatSubmit, Restful.SUCCESS().build());
            redisUtilsMock.verify(() -> RedisUtils.deleteObject(anyString()), never());

            repeatSubmitAspect.doBefore(joinPoint, repeatSubmit);
            repeatSubmitAspect.doAfterReturning(joinPoint, repeatSubmit, Restful.ERROR_PARAMS().build());
            redisUtilsMock.verify(() -> RedisUtils.deleteObject(keyCaptor.getValue()));
        }
    }

    @Test
    @DisplayName("异常抛出时释放防重 key")
    void shouldReleaseKeyWhenExceptionThrown() throws Exception {
        Method method = SubmitFixture.class.getDeclaredMethod("submit");
        RepeatSubmit repeatSubmit = method.getAnnotation(RepeatSubmit.class);
        JoinPoint joinPoint = buildJoinPoint(method);

        try (MockedStatic<SaManager> saManagerMock = mockStatic(SaManager.class);
             MockedStatic<ServletUtil> servletUtilMock = mockStatic(ServletUtil.class);
             MockedStatic<RedisUtils> redisUtilsMock = mockStatic(RedisUtils.class)) {
            saManagerMock.when(SaManager::getConfig).thenReturn(buildSaTokenConfig());
            servletUtilMock.when(ServletUtil::getRequest).thenReturn(buildRequest());
            redisUtilsMock.when(() -> RedisUtils.setObjectIfAbsent(anyString(), anyString(), any(Duration.class)))
                    .thenReturn(true);
            ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);

            repeatSubmitAspect.doBefore(joinPoint, repeatSubmit);
            redisUtilsMock.verify(() -> RedisUtils.setObjectIfAbsent(
                    keyCaptor.capture(), eq(""), eq(Duration.ofSeconds(5))));
            repeatSubmitAspect.doAfterThrowing(joinPoint, repeatSubmit, new IllegalStateException("业务异常"));

            redisUtilsMock.verify(() -> RedisUtils.deleteObject(keyCaptor.getValue()));
        }
    }

    private MockHttpServletRequest buildRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/sys-user/add");
        request.addHeader("Authorization", "token-abc");
        return request;
    }

    private SaTokenConfig buildSaTokenConfig() {
        SaTokenConfig config = new SaTokenConfig();
        config.setTokenName("Authorization");
        return config;
    }

    private JoinPoint buildJoinPoint(Method method) {
        MethodSignature signature = mock(MethodSignature.class);
        when(signature.getMethod()).thenReturn(method);
        JoinPoint joinPoint = mock(JoinPoint.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.getArgs()).thenReturn(new Object[0]);
        return joinPoint;
    }

    private static class SubmitFixture {

        @RepeatSubmit(interval = 5000, message = "请勿重复提交")
        private void submit() {
        }

        @RepeatSubmit(interval = 500)
        private void fastSubmit() {
        }
    }
}
