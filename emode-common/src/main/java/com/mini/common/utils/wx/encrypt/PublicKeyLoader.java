package com.mini.common.utils.wx.encrypt;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.exception.service.EModeServiceException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class PublicKeyLoader {
    public static PublicKey loadPublicKeyFromString(String publicKeyPath) {
        PublicKey publicKey = null;
        try {
            String publicKeyStr = new String(Files.readAllBytes(Paths.get(publicKeyPath)));
            // 移除PEM头尾并移除换行符和空格
            String pemContent = publicKeyStr.replaceAll("-----(BEGIN|END) PUBLIC KEY-----", "")
                    .replaceAll("\n", "")
                    .trim(); // 移除换行符并修剪字符串
            // Base64解码
            byte[] keyBytes = Base64.getDecoder().decode(pemContent);
            // 使用KeyFactory生成PublicKey
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);

            KeyFactory kf = KeyFactory.getInstance("RSA"); // 对于RSA公钥
            publicKey = kf.generatePublic(spec);
        } catch (NoSuchAlgorithmException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "不支持的算法: RSA");
        } catch (InvalidKeySpecException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "无效的密钥规范");
        } catch (IOException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "IO异常: " + e.getMessage());
        }
        return publicKey;
    }

    public static void main(String[] args) {
        try {
            String publicKeyStr = "-----BEGIN PUBLIC KEY-----\n" +
                    "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAw3va09AoOsDq9MlD5wBQ\n" +
                    "M0CqdEMengrrTgf3+070+fG2Rh/BT8F0Sbi7zUwFoo43kglpUzvDdkzsKE3KRgul\n" +
                    "W1q2DW4jdeV/6K2uTJRkCkT+U3yx0SZ2NJ549ga/yyXMz76LKIoJb7m0F40dM6sb\n" +
                    "1agND/FHd5YJeM6v5qu1C8hZil3BAOJQTLJI6DidmfJ0bce1R3xWBLM0TNR1WAGY\n" +
                    "Dl8+UHvOW34RjVEIzD7xbAJxJiFMoelP/YYteNdI5tX0gDx5Aa5VskW0ykRmbNyX\n" +
                    "kNoQShNmsd62dgETMhCMbhZcKRqyPfQzeR8Pkv107z4oLnrfY4/fdwphq0aVjQjl\n" +
                    "bQIDAQAB\n" +
                    "-----END PUBLIC KEY-----"; // 例如从网络获取的公钥字符串
            PublicKey publicKey = loadPublicKeyFromString(publicKeyStr);

            String hash = "1554209980\n" +
                    "c5ac7061fccab6bf3e254dcf98995b8c\n" +
                    "{\"data\":[{\"serial_no\":\"5157F09EFDC096DE15EBE81A47057A7232F1B8E1\",\"effective_time\":\"2018-03-26T11:39:50+08:00\",\"expire_time\":\"2023-03-25T11:39:50+08:00\",\"encrypt_certificate\":{\"algorithm\":\"AEAD_AES_256_GCM\",\"nonce\":\"d215b0511e9c\",\"associated_data\":\"certificate\",\"ciphertext\":\"...\"}}]}\n";
            byte[] decode = Base64.getDecoder().decode("mfI1CPqvBrgcXfgXMFjdNIhBf27ACE2YyeWsWV9ZI7T7RU0vHvbQpu9Z32ogzc+k8ZC5n3kz7h70eWKjgqNdKQF0eRp8mVKlmfzMLBVHbssB9jEZEDXThOX1XFqX7s7ymia1hoHQxQagPGzkdWxtlZPZ4ZPvr1RiqkgAu6Is8MZgXXrRoBKqjmSdrP1N7uxzJ/cjfSiis9FiLjuADoqmQ1P7p2N876YPAol7Rn0+GswwAwxldbdLrmVSjfytfSBJFqTMHn4itojgxSWWN1byuckQt8hSTEv/Lg97QoeGniYP17T80pJeQyL3b+295FPHSO2AtvCgyIbKMZ0BALilAA==");

            Signature signVer = Signature.getInstance("SHA256withRSA");
            signVer.initVerify(publicKey); // 初始化验证对象，使用公钥

            signVer.update(hash.getBytes()); // 更新验证对象，使用消息的哈希值
            boolean verify = signVer.verify(decode);// 验证签名是否有效

            System.out.println(verify);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
