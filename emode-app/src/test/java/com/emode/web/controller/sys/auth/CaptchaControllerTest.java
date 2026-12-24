package com.emode.web.controller.sys.auth;

import com.emode.common.constant.RedisConstant;
import com.emode.common.model.CaptchaModel;
import com.emode.common.utils.bean.SpringBean;
import com.emode.common.utils.redis.RedisUtils;
import com.emode.common.utils.webmvc.Restful;
import com.emode.core.config.properties.CaptchaProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;

import java.lang.reflect.Field;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

/**
 * 验证码接口测试
 */
class CaptchaControllerTest {

    private CaptchaProperties captchaProperties;

    private CaptchaController captchaController;

    @BeforeAll
    static void initRedisClient() throws Exception {
        // 初始化 RedisUtils 的静态 RedissonClient，避免单元测试依赖 Spring 容器
        ConfigurableListableBeanFactory beanFactory = mock(ConfigurableListableBeanFactory.class);
        when(beanFactory.getBean(RedissonClient.class)).thenReturn(mock(RedissonClient.class));
        Field beanFactoryField = SpringBean.class.getDeclaredField("beanFactory");
        beanFactoryField.setAccessible(true);
        beanFactoryField.set(null, beanFactory);
    }

    @BeforeEach
    void setUp() {
        captchaProperties = new CaptchaProperties();
        captchaProperties.setWeight(130);
        captchaProperties.setHeight(48);
        captchaProperties.setLen(4);
        captchaProperties.setExpiration(5);
        captchaController = new CaptchaController(captchaProperties);
    }

    @Test
    @DisplayName("验证码关闭时返回关闭状态且不写入 Redis")
    void shouldReturnDisabledWhenCaptchaOff() {
        captchaProperties.setEnabled(false);

        try (MockedStatic<RedisUtils> redisUtilsMock = mockStatic(RedisUtils.class)) {
            Restful<CaptchaModel> result = captchaController.getCode();

            assertThat(result.getCode()).isEqualTo(200);
            assertThat(result.getObject().isCaptchaOnOff()).isFalse();
            assertThat(result.getObject().getUuid()).isNull();
            assertThat(result.getObject().getBase64()).isNull();
            redisUtilsMock.verify(() -> RedisUtils.setCacheObject(
                    anyString(), any(), any(Duration.class)), never());
        }
    }

    @Test
    @DisplayName("验证码开启时生成图片并缓存 5 分钟小写验证码")
    void shouldGenerateCaptchaAndCacheCode() {
        captchaProperties.setEnabled(true);

        try (MockedStatic<RedisUtils> redisUtilsMock = mockStatic(RedisUtils.class)) {
            Restful<CaptchaModel> result = captchaController.getCode();

            CaptchaModel captchaModel = result.getObject();
            assertThat(captchaModel.isCaptchaOnOff()).isTrue();
            assertThat(captchaModel.getUuid()).isNotBlank();
            assertThat(captchaModel.getBase64()).isNotBlank();

            ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
            ArgumentCaptor<String> codeCaptor = ArgumentCaptor.forClass(String.class);
            redisUtilsMock.verify(() -> RedisUtils.setCacheObject(
                    keyCaptor.capture(), codeCaptor.capture(), eq(Duration.ofMinutes(5))));
            assertThat(keyCaptor.getValue()).isEqualTo(RedisConstant.CAPTCHA_CODE_KEY + captchaModel.getUuid());
            assertThat(codeCaptor.getValue()).hasSize(4).isLowerCase();
        }
    }
}
