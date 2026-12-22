package com.mini.common.utils.wx.encrypt;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.exception.service.EModeServiceException;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

/**
 * 加载私钥
 */
public class PrivateKeyLoader {
    private PrivateKeyLoader() {
    }

    public static PrivateKey loadPrivateKey(String filePath) {
        PrivateKey privateKey = null;
        try {
            // 读取文件内容
            String key = new String(Files.readAllBytes(Paths.get(filePath)));
            // 移除PEM头尾
            key = key.replaceAll("-----(BEGIN|END) PRIVATE KEY-----", "").replaceAll("\\s", "");
            // Base64解码
            byte[] keyBytes = Base64.getDecoder().decode(key);

            // 使用PKCS8EncodedKeySpec和KeyFactory生成PrivateKey实例
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            privateKey = kf.generatePrivate(keySpec);
        } catch (NoSuchAlgorithmException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "不支持的算法: RSA");
        } catch (InvalidKeySpecException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "无效的密钥规范");
        } catch (Exception e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "秘钥加载失败: " + e.getMessage());
        }
        return privateKey;
    }

    private static String signData(String data, PrivateKey privateKey) throws NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        Signature sha256withRSA = Signature.getInstance("SHA256withRSA");
        sha256withRSA.initSign(privateKey);
        sha256withRSA.update(data.getBytes());

        byte[] signatureBytes = sha256withRSA.sign();
        return Base64.getEncoder().encodeToString(signatureBytes);
    }

    public static void main(String[] args) {
        String dataToSign = "POST\n/v3/pay/transactions/jsapi\n1554208460\n593BEC0C930BF1AFEB40B4A08C8FB242\n{\"appid\":\"wxd678efh567hg6787\",\"mchid\":\"1230000109\",\"description\":\"Image形象店-深圳腾大-QQ公仔\",\"out_trade_no\":\"1217752501201407033233368018\",\"notify_url\":\"https://www.weixin.qq.com/wxpay/pay.php\",\"amount\":{\"total\":100,\"currency\":\"CNY\"},\"payer\":{\"openid\":\"oUpF8uMuAJO_M2pxb1Q9zNjWeS6o\"}}\n";
        String privateKeyPath = "/Users/zhonghanlu/Downloads/qzbm/apiclient_test_key_pkcs8.pem";

        try {
            PrivateKey privateKey = loadPrivateKey(privateKeyPath);
            String signature = signData(dataToSign, privateKey);
            System.out.println("Signature: " + signature);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
