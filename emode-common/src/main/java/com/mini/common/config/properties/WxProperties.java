package com.mini.common.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhl
 * @create 2025/4/3 14:14
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "wx")
public class WxProperties {

    /**
     * appid
     */
    private String appId;

    /**
     * 商户号
     */
    private String mchId;

    /**
     * 秘钥
     */
    private String secret;

    /**
     * 公众号appid
     */
    private String gzhAppId;

    /**
     * 公众号秘钥
     */
    private String gzhAppSecret;

    /**
     * 证书序列号
     */
    private String serialNo;

    /**
     * apiV3
     */
    private String apiV3;

    /**
     * 公钥
     */
    private String publicKeyPath;

    /**
     * 私钥
     */
    private String privateKeyPath;

    /**
     * 回调地址
     */
    private String notifyUrl;

}
