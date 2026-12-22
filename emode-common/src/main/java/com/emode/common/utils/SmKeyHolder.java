package com.emode.common.utils;

/**
 * 国密密钥持有器，由 SmCryptoProperties 启动时注入，避免密钥硬编码在工具类中。
 */
public final class SmKeyHolder {

    private SmKeyHolder() {
    }

    /**
     * 默认演示密钥，生产环境请通过 sm.crypto.* 配置覆盖
     */
    private static volatile String publicKey = "04298364ec840088475eae92a591e01284d1abefcda348b47eb324bb521bb03b0b2a5bc393f6b71dabb8f15c99a0050818b56b23f31743b93df9cf8948f15ddb54";

    private static volatile String privateKey = "3037723d47292171677ec8bd7dc9af696c7472bc5f251b2cec07e65fdef22e25";

    private static volatile String sm4Key = "0123456789abcdeffedcba9876543210";

    private static volatile String sm4Iv = "fedcba98765432100123456789abcdef";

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
