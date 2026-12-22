package com.emode.common.config.properties;

import com.emode.common.utils.SmKeyHolder;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * 国密密钥配置
 * 生产环境请通过环境变量或配置中心覆盖，勿使用默认演示密钥。
 */
@Data
@Component
@ConfigurationProperties(prefix = "sm.crypto")
public class SmCryptoProperties {

    /**
     * SM2 公钥（16 进制，与前端 sm-crypto 公钥保持一致）
     */
    private String publicKey;

    /**
     * SM2 私钥（16 进制）
     */
    private String privateKey;

    /**
     * SM4 对称密钥（16 进制，128 bit）
     */
    private String sm4Key;

    /**
     * SM4 CBC 向量（16 进制，128 bit）
     */
    private String sm4Iv;

    @PostConstruct
    public void init() {
        SmKeyHolder.update(publicKey, privateKey, sm4Key, sm4Iv);
    }
}
