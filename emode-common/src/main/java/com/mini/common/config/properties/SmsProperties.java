package com.mini.common.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "sms")
public class SmsProperties {

    private boolean enabled;

    private String accessKeyId;

    private String accessKeySecret;

    private String signName;

    /**
     * 课时购买通知
     */
    private String templateCodeBuy;

    /**
     * 课时核销通知
     */
    private String templateCodeVerify;

    /**
     * 课时预警通知
     */
    private String templateCodeWarning;

    /**
     * 课时消耗通知
     */
    private String templateCodeConsume;

    /**
     * 退款通知
     */
    private String templateCodeRefund;
}
