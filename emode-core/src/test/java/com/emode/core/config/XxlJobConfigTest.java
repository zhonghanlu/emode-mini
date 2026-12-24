package com.emode.core.config;

import com.emode.core.config.properties.XxlJobProperties;
import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * xxl-job 执行器配置测试
 */
class XxlJobConfigTest {

    @Test
    @DisplayName("默认配置不启用 xxl-job 执行器")
    void defaultPropertiesShouldBeDisabled() {
        XxlJobProperties properties = new XxlJobProperties();

        assertThat(properties.isEnabled()).isFalse();
        assertThat(properties.getAdmin().getAddresses()).isEqualTo("http://127.0.0.1:8080/xxl-job-admin");
        assertThat(properties.getExecutor().getAppName()).isEqualTo("emode-executor");
        assertThat(properties.getExecutor().getPort()).isEqualTo(9999);
        assertThat(properties.getExecutor().getLogRetentionDays()).isEqualTo(30);
    }

    @Test
    @DisplayName("执行器实例使用 xxl.job 配置项")
    void xxlJobExecutorShouldUseConfiguredProperties() {
        XxlJobProperties properties = new XxlJobProperties();
        properties.setAccessToken("access-token");
        properties.getAdmin().setAddresses("http://127.0.0.1:18080/xxl-job-admin");
        properties.getExecutor().setAppName("emode-executor-test");
        properties.getExecutor().setAddress("http://127.0.0.1:9998/");
        properties.getExecutor().setIp("127.0.0.1");
        properties.getExecutor().setPort(9998);
        properties.getExecutor().setLogPath("/tmp/xxl-job");
        properties.getExecutor().setLogRetentionDays(15);

        XxlJobSpringExecutor executor = new XxlJobConfig(properties).xxlJobExecutor();

        assertThat(ReflectionTestUtils.getField(executor, "adminAddresses"))
                .isEqualTo("http://127.0.0.1:18080/xxl-job-admin");
        assertThat(ReflectionTestUtils.getField(executor, "accessToken")).isEqualTo("access-token");
        assertThat(ReflectionTestUtils.getField(executor, "appname")).isEqualTo("emode-executor-test");
        assertThat(ReflectionTestUtils.getField(executor, "address")).isEqualTo("http://127.0.0.1:9998/");
        assertThat(ReflectionTestUtils.getField(executor, "ip")).isEqualTo("127.0.0.1");
        assertThat(ReflectionTestUtils.getField(executor, "port")).isEqualTo(9998);
        assertThat(ReflectionTestUtils.getField(executor, "logPath")).isEqualTo("/tmp/xxl-job");
        assertThat(ReflectionTestUtils.getField(executor, "logRetentionDays")).isEqualTo(15);
    }
}
