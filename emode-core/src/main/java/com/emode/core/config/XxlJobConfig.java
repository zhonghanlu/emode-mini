package com.emode.core.config;

import com.emode.core.config.properties.XxlJobProperties;
import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * xxl-job 执行器配置
 *
 * @author zhl
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class XxlJobConfig {

    private final XxlJobProperties xxlJobProperties;

    /**
     * 注册 xxl-job 执行器，任务在 xxl-job-admin 调度中心配置与触发
     */
    @Bean
    @ConditionalOnProperty(prefix = "xxl.job", name = "enabled", havingValue = "true")
    public XxlJobSpringExecutor xxlJobExecutor() {
        XxlJobProperties.Admin admin = xxlJobProperties.getAdmin();
        XxlJobProperties.Executor executor = xxlJobProperties.getExecutor();
        log.info("初始化 xxl-job 执行器，appname：{}，调度中心：{}，端口：{}",
                executor.getAppName(), admin.getAddresses(), executor.getPort());

        XxlJobSpringExecutor xxlJobExecutor = new XxlJobSpringExecutor();
        xxlJobExecutor.setAdminAddresses(admin.getAddresses());
        xxlJobExecutor.setAccessToken(xxlJobProperties.getAccessToken());
        xxlJobExecutor.setAppname(executor.getAppName());
        xxlJobExecutor.setAddress(executor.getAddress());
        xxlJobExecutor.setIp(executor.getIp());
        xxlJobExecutor.setPort(executor.getPort());
        xxlJobExecutor.setLogPath(executor.getLogPath());
        xxlJobExecutor.setLogRetentionDays(executor.getLogRetentionDays());
        return xxlJobExecutor;
    }
}
