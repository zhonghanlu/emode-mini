package com.emode.common.utils;

/**
 * 国密密钥持有器，由 SmCryptoProperties 启动时注入，避免密钥硬编码在工具类中。
 */
public final class SmKeyHolder {

    private SmKeyHolder() {
    }

    /**
     * 国密密钥完全由配置注入（sm.crypto.*），不在代码中保留默认值；
     * 开发环境演示密钥见 application-dev.yml，生产环境必须通过环境变量注入。
     */
    private static volatile String publicKey;

    private static volatile String privateKey;

    private static volatile String sm4Key;

    private static volatile String sm4Iv;

    public static String getPublicKey() {
        return publicKey;
    }

    public static String getPrivateKey() {
        return privateKey;
    }

    public static String getSm4Key() {
        return sm4Key;
    }

    public static String getSm4Iv() {
        return sm4Iv;
    }

    public static void update(String publicKey, String privateKey, String sm4Key, String sm4Iv) {
        if (publicKey != null && !publicKey.trim().isEmpty()) {
            SmKeyHolder.publicKey = publicKey.trim();
        }
        if (privateKey != null && !privateKey.trim().isEmpty()) {
            SmKeyHolder.privateKey = privateKey.trim();
        }
        if (sm4Key != null && !sm4Key.trim().isEmpty()) {
            SmKeyHolder.sm4Key = sm4Key.trim();
        }
        if (sm4Iv != null && !sm4Iv.trim().isEmpty()) {
            SmKeyHolder.sm4Iv = sm4Iv.trim();
        }
    }
}
