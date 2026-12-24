package com.emode.core.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Profiles;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 生产环境启动安全校验。
 * 在配置加载完成后、容器刷新之前执行，缺少关键安全配置或仍使用演示默认值时直接阻止启动。
 *
 * @author zhl
 */
public class ProdSecurityEnvironmentPostProcessor implements EnvironmentPostProcessor {

    private static final String PROD_PROFILE = "prod";

    private static final String MINIO_UTIL_CLASS = "com.emode.plugin.minio.MinIoUtil";

    private static final String MINIO_DEFAULT_CREDENTIAL = "minioadmin";

    private static final int MIN_JWT_SECRET_LENGTH = 32;

    /**
     * 演示/弱 JWT 密钥黑名单（仅用于校验拦截）
     */
    private static final List<String> DEMO_JWT_SECRETS = Arrays.asList(
            "abcdefghijklmnopqrstuvwxyz",
            "123456",
            "changeit");

    /**
     * 开发环境演示国密密钥黑名单（仅用于校验拦截，避免复制到生产）
     */
    private static final List<String> DEMO_SM_KEYS = Arrays.asList(
            "04298364ec840088475eae92a591e01284d1abefcda348b47eb324bb521bb03b0b2a5bc393f6b71dabb8f15c99a0050818b56b23f31743b93df9cf8948f15ddb54",
            "3037723d47292171677ec8bd7dc9af696c7472bc5f251b2cec07e65fdef22e25",
            "0123456789abcdeffedcba9876543210",
            "fedcba98765432100123456789abcdef");

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        if (!environment.acceptsProfiles(Profiles.of(PROD_PROFILE))) {
            return;
        }

        List<String> errors = new ArrayList<>();
        validateJwtSecret(environment, errors);
        validateSmKeys(environment, errors);
        validateMinio(environment, errors);
        if (!errors.isEmpty()) {
            throw new IllegalStateException("生产环境安全配置校验失败（profile=prod）：\n- "
                    + String.join("\n- ", errors));
        }
    }

    private void validateJwtSecret(ConfigurableEnvironment environment, List<String> errors) {
        String property = "sa-token.jwt-secret-key";
        String jwtSecret = environment.getProperty(property, "");
        if (!StringUtils.hasText(jwtSecret)) {
            errors.add("SA_TOKEN_JWT_SECRET 未配置（" + property + "）");
        } else if (DEMO_JWT_SECRETS.contains(jwtSecret)) {
            errors.add("SA_TOKEN_JWT_SECRET 仍为演示默认值，请更换为随机强密钥");
        } else if (jwtSecret.length() < MIN_JWT_SECRET_LENGTH) {
            errors.add("SA_TOKEN_JWT_SECRET 长度不足，至少需要 " + MIN_JWT_SECRET_LENGTH + " 个字符");
        }
    }

    private void validateSmKeys(ConfigurableEnvironment environment, List<String> errors) {
        validateSmKey(environment, errors, "SM_CRYPTO_PUBLIC_KEY", "sm.crypto.public-key");
        validateSmKey(environment, errors, "SM_CRYPTO_PRIVATE_KEY", "sm.crypto.private-key");
        validateSmKey(environment, errors, "SM_CRYPTO_SM4_KEY", "sm.crypto.sm4-key");
        validateSmKey(environment, errors, "SM_CRYPTO_SM4_IV", "sm.crypto.sm4-iv");
    }

    private void validateSmKey(ConfigurableEnvironment environment, List<String> errors, String envName, String property) {
        String value = environment.getProperty(property, "");
        if (!StringUtils.hasText(value)) {
            errors.add(envName + " 未配置（" + property + "）");
        } else if (DEMO_SM_KEYS.contains(value.trim())) {
            errors.add(envName + " 仍为开发环境演示密钥，请重新生成并替换");
        }
    }

    private void validateMinio(ConfigurableEnvironment environment, List<String> errors) {
        if (!ClassUtils.isPresent(MINIO_UTIL_CLASS, getClass().getClassLoader())) {
            return;
        }
        validateMinioCredential(environment, errors, "MINIO_ACCESS_KEY", "minio.accessKey");
        validateMinioCredential(environment, errors, "MINIO_SECRET_KEY", "minio.secretKey");
        if (!StringUtils.hasText(environment.getProperty("minio.endPoint", ""))) {
            errors.add("MINIO_ENDPOINT 未配置（minio.endPoint）");
        }
    }

    private void validateMinioCredential(ConfigurableEnvironment environment, List<String> errors,
                                         String envName, String property) {
        String value = environment.getProperty(property, "");
        if (!StringUtils.hasText(value) || MINIO_DEFAULT_CREDENTIAL.equals(value)) {
            errors.add(envName + " 未配置或仍为默认值 " + MINIO_DEFAULT_CREDENTIAL);
        }
    }
}
