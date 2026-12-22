package com.mini.common.utils.wx.encrypt;

import com.mini.common.config.properties.WxProperties;
import com.mini.common.enums.str.MethodType;
import com.mini.common.enums.str.WxSignaturePayType;
import com.mini.common.enums.str.WxSignatureType;
import com.mini.common.exception.service.EModeServiceException;
import org.apache.commons.lang3.RandomStringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.security.*;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author zhl
 * @create 2025/4/3 9:32
 */
@Component
public class WxSignature {

    @Resource
    private WxProperties wxProperties;

    private PrivateKey privateKey = null;

    private PublicKey publicKey = null;

    private static final String ALGORITHM = "SHA256withRSA";

    /**
     * @param wxSignatureType 请求类型
     * @param methodType      http类型
     * @param url             请求地址
     * @param body            请求体
     *                        HTTP请求方法\n
     *                        URL\n
     *                        请求时间戳\n
     *                        请求随机串\n
     *                        请求报文主体\n
     * @return 签名值
     */
    public String signature(WxSignatureType wxSignatureType, MethodType methodType, String url, String body) {

        if (Objects.isNull(wxSignatureType)) {
            throw new EModeServiceException("签名失败,签名类型不能为空");
        }

        // 初始化私钥
        initPrivateKey();

        // 请求时间戳
        long timestamp = timestamp();
        // 请求随机串
        String randomString = randomString();

        String rasData = "";

        switch (wxSignatureType) {
            case PATH:
                rasData = pathSignature(methodType, url, timestamp, randomString);
                break;
            case BODY:
                rasData = bodySignature(methodType, url, timestamp, randomString, body);
                break;
            case QUERY:
                rasData = querySignature(methodType, url, timestamp, randomString, body);
                break;
            case PIC:
                rasData = picSignature(methodType, url, timestamp, randomString, body);
                break;

        }

        // 签名
        String res = rsaSignature(rasData);
        // 封装签名头信息
        return "WECHATPAY2-SHA256-RSA2048 " +
                "mchid=" + "\"" + wxProperties.getMchId() + "\"" + "," +
                "nonce_str=" + "\"" + randomString + "\"" + "," +
                "signature=" + "\"" + res + "\"" + "," +
                "timestamp=" + "\"" + timestamp + "\"" + "," +
                "serial_no=" + "\"" + wxProperties.getSerialNo() + "\"";
    }

    /**
     * @param wxSignaturePayType 请求类型
     * @param prepayId           预支付id
     *                           小程序appID\n
     *                           时间戳\n
     *                           随机字符串\n
     *                           prepay_id\n
     * @return 签名值
     */
    public Map<String, String> signatureForPay(WxSignaturePayType wxSignaturePayType, String prepayId) {

        if (Objects.isNull(wxSignaturePayType)) {
            throw new EModeServiceException("签名失败,签名类型不能为空");
        }

        // 初始化私钥
        initPrivateKey();

        // 请求时间戳
        long timestamp = timestamp();
        // 请求随机串
        String randomString = randomString();

        String rasData = "";

        switch (wxSignaturePayType) {
            case APP:
                rasData = appSignature(prepayId);
                break;
            case JSAPI:
                rasData = jsapiSignature(prepayId);
                break;
            case MINI:
                rasData = miniSignature(prepayId, timestamp, randomString);
                break;
        }

        // 签名
        String res = rsaSignature(rasData);

        Map<String, String> map = new HashMap<>();
        map.put("timeStamp", String.valueOf(timestamp));
        map.put("nonceStr", randomString);
        map.put("package", "prepay_id=" + prepayId);
        map.put("signType", "RSA");
        map.put("paySign", res);
        return map;
    }


    /**
     * 构建验签串
     *
     * @param timestamp   时间戳
     * @param nonce       随机串
     * @param requestBody 请求体
     */
    public String buildVerifyString(String timestamp, String nonce, String requestBody) {
        return timestamp + "\n" + nonce + "\n" + requestBody + "\n";
    }

    /**
     * 小程序调起支付签名
     */
    private String miniSignature(String prepayId, long timestamp, String randomString) {
        return wxProperties.getAppId() + "\n" + timestamp + "\n" + randomString + "\n" + "prepay_id=" + prepayId + "\n";
    }

    /**
     * jsapi调起支付签名
     */
    private String jsapiSignature(String prepayId) {
        return "";
    }

    /**
     * app调起支付签名
     */
    private String appSignature(String prepayId) {
        return "";
    }


    /**
     * path 签名值
     */
    private String pathSignature(MethodType methodType, String url, long timestamp, String randomString) {
        return methodType.getStringValue() + "\n" + url + "\n" + timestamp + "\n" + randomString + "\n" + "\n";
    }

    /**
     * body 签名值
     */
    private String bodySignature(MethodType methodType, String url, long timestamp, String randomString, String body) {
        return methodType.getStringValue() + "\n" + url + "\n" + timestamp + "\n" + randomString + "\n" + body + "\n";
    }

    /**
     * query 签名值
     */
    private String querySignature(MethodType methodType, String url, long timestamp, String randomString, String body) {
        return methodType.getStringValue() + "\n" + url + "\n" + timestamp + "\n" + randomString + "\n" + "\n";
    }


    /**
     * 图片请求
     */
    private String picSignature(MethodType methodType, String url, long timestamp, String randomString, String body) {
        return "";
    }


    /**
     * 初始化私钥
     */
    private void initPrivateKey() {
        if (privateKey == null) {
            privateKey = PrivateKeyLoader.loadPrivateKey(wxProperties.getPrivateKeyPath());
        }
    }

    /**
     * 初始化公钥
     */
    private void initPublicKey() {
        if (publicKey == null) {
            publicKey = PublicKeyLoader.loadPublicKeyFromString(wxProperties.getPublicKeyPath());
        }
    }

    /**
     * 对数据进行签名
     */
    @NotNull
    private String rsaSignature(String rasData) {
        String res = "";
        try {
            Signature sha256withRSA = Signature.getInstance(ALGORITHM);
            sha256withRSA.initSign(privateKey);
            assert rasData != null;
            sha256withRSA.update(rasData.getBytes());

            res = Base64.getEncoder().encodeToString(sha256withRSA.sign());
        } catch (NoSuchAlgorithmException e) {
            throw new EModeServiceException("签名失败,未找到对应的算法");
        } catch (SignatureException e) {
            throw new EModeServiceException("签名失败，签名异常");
        } catch (InvalidKeyException e) {
            throw new EModeServiceException("签名失败，非法密钥");
        }
        return res;
    }

    /**
     * 验签
     */
    public Boolean verifySignature(String verifyStr, String signature) {
        initPublicKey();

        byte[] decode = Base64.getDecoder().decode(signature);

        boolean verify = false;// 验证签名是否有效
        try {
            Signature signVer = Signature.getInstance("SHA256withRSA");
            signVer.initVerify(publicKey); // 初始化验证对象，使用公钥
            signVer.update(verifyStr.getBytes());
            verify = signVer.verify(decode);
        } catch (NoSuchAlgorithmException e) {
            throw new EModeServiceException("签名失败,未找到对应的算法");
        } catch (InvalidKeyException e) {
            throw new EModeServiceException("签名失败，非法密钥");
        } catch (SignatureException e) {
            throw new EModeServiceException("签名失败，签名异常");
        }
        return verify;
    }

    /**
     * 随机字符串
     */
    private String randomString() {
        return RandomStringUtils.randomAlphanumeric(32);
    }

    /**
     * 随机字符串
     */
    private long timestamp() {
        return System.currentTimeMillis() / 1000;
    }
}
