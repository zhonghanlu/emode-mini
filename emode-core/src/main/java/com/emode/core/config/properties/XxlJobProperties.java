package com.emode.core.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * xxl-job 执行器配置
 *
 * @author zhl
 */
@Data
@Component
@ConfigurationProperties(prefix = "xxl.job")
public class XxlJobProperties {

    /**
     * 是否启用执行器
     */
    private boolean enabled = false;

    /**
     * 调度中心通讯 token
     */
    private String accessToken;

    /**
     * 调度中心配置
     */
    private Admin admin = new Admin();

    /**
     * 执行器配置
     */
    private Executor executor = new Executor();

    @Data
    public static class Admin {

        /**
         * 调度中心部署根地址，多个地址逗号分隔
         */
        private String addresses = "http://127.0.0.1:8080/xxl-job-admin";
    }

    @Data
    public static class Executor {

        /**
         * 执行器 AppName
         */
        private String appName = "emode-executor";

        /**
         * 执行器注册地址，为空时使用内嵌服务地址自动注册
         */
        private String address;

        /**
         * 执行器 IP，为空时自动获取
         */
        private String ip;

        /**
         * 执行器端口
         */
        private int port = 9999;

        /**
         * 执行器运行日志文件存储路径
         */
        private String logPath = "./logs/xxl-job";

        /**
         * 执行器日志保存天数
         */
        private int logRetentionDays = 30;
    }
}
