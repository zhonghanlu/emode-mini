package com.emode.plugin.judge.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * go-judge 服务配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "go-judge")
public class GoJudgeProperties {

    /**
     * go-judge 服务地址，例如 http://127.0.0.1:5050
     */
    private String url;

    /**
     * 默认 CPU 限制（纳秒），10 秒
     */
    private Long defaultCpuLimit = 10_000_000_000L;

    /**
     * 默认内存限制（字节），256 MB
     */
    private Long defaultMemoryLimit = 268_435_456L;

    /**
     * 默认进程数限制
     */
    private Long defaultProcLimit = 50L;
}
