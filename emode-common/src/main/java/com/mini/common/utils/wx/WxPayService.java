package com.mini.common.utils.wx;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mini.common.config.properties.WxProperties;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.str.MethodType;
import com.mini.common.enums.str.WxSignaturePayType;
import com.mini.common.enums.str.WxSignatureType;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.http.HttpClientUtil;
import com.mini.common.utils.wx.encrypt.AesUtil;
import com.mini.common.utils.wx.encrypt.WxSignature;
import com.mini.common.utils.wx.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author : zhl
 * @Date: 2025/4/8 19:16
 * @Description: 微信支付业务类
 */
@Component
@RequiredArgsConstructor
public class WxPayService {

    private final WxProperties wxProperties;

    private final WxSignature wxSignature;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String APPLICATION_JSON = "application/json";

    private static final String AUTHORIZATION = "Authorization";

    private static final String ACCEPT = "Accept";

    private static final String CONTENT_TYPE = "Content-Type";

    // 微信支付主域名地址
    private static final String WX_PAY_URL = "https://api.mch.weixin.qq.com";

    // JSAPI/小程序支付 获取预支付id
    private static final String WX_PAY_PREPAY_ID_URL = "/v3/pay/transactions/jsapi";

    // 预支付
    private static final String WX_PREPAY_URL = WX_PAY_URL + WX_PAY_PREPAY_ID_URL;

    // 商户查询订单状态
    private static final String WX_PAY_QUERY_STATUS_URL = "/v3/pay/transactions/out-trade-no/";

    // 商户查询接口地址
    private static final String WX_PAY_QUERY_URL = WX_PAY_URL + WX_PAY_QUERY_STATUS_URL;

    // 退款申请接口地址
    private static final String WX_PAY_APPLY_URL = "/v3/refund/domestic/refunds";

    // 退款接口地址完整地址
    private static final String WX_PAY_REFUND_URL = WX_PAY_URL + WX_PAY_APPLY_URL;

    // 退款查询接口地址
    private static final String WX_PAY_REFUND_QUERY_URL = "/v3/refund/domestic/refunds/";

    // 退款结果查询地址完整地址
    private static final String WX_PAY_REFUND_RES_QUERY_URL = WX_PAY_URL + WX_PAY_REFUND_QUERY_URL;

    // 交易订单查询接口地址
    private static final String WX_PAY_BILL_QUERY_URL = "/v3/bill/tradebill";

    // 交易订单查询地址完整地址
    private static final String WX_PAY_BILL_QUERY_URL_COMPLETE = WX_PAY_URL + WX_PAY_BILL_QUERY_URL;

    // 账单下载错误码
    private static final List<String> WX_PAY_BILL_ERROR_CODE = Arrays.asList("INVALID_REQUEST", "NO_STATEMENT_EXIST", "STATEMENT_CREATING", "FREQUENCY_LIMITED");

    /**
     * 获取prepayId
     *
     * @param payDTO 预支付参数
     * @return 预支付id
     */
    public String getPrepayId(WxPayDTO payDTO) {
        Map<String, String> headerMap = new HashMap<>();
        // 获取签名 忽略null值
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        Map readValue = null;
        try {
            String payBody = objectMapper.writeValueAsString(payDTO);
            String signature = wxSignature.signature(WxSignatureType.BODY, MethodType.POST, WX_PAY_PREPAY_ID_URL, payBody);
            headerMap.put(AUTHORIZATION, signature);
            headerMap.put(ACCEPT, APPLICATION_JSON);
            headerMap.put(CONTENT_TYPE, APPLICATION_JSON);

            String res = HttpClientUtil.doPostJson(WX_PREPAY_URL, payBody, headerMap);

            readValue = objectMapper.readValue(res, Map.class);
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "获取prepayId失败");
        }
        return String.valueOf(readValue.get("prepay_id"));
    }

    /**
     * 小程序调起支付
     */
    public Map<String, String> getPaySignMap(WxSignaturePayType wxSignaturePayType, String prepayId) {
        return wxSignature.signatureForPay(wxSignaturePayType, prepayId);
    }

    /**
     * 支付回调验签
     */
    public boolean verify(String timestamp, String nonce, String requestBody, String signature) {
        // 构建验签串
        String verifyString = wxSignature.buildVerifyString(timestamp, nonce, requestBody);
        // 验签
        return wxSignature.verifySignature(verifyString, signature);
    }

    /**
     * 解密回调信息
     */
    public WxPayBackDTO decryptBackInfo(WeResourcedDTO weResourcedDTO) {
        AesUtil aesUtil = new AesUtil(wxProperties.getApiV3().getBytes(StandardCharsets.UTF_8));
        String decryptedData = aesUtil.decryptToString(weResourcedDTO.getAssociated_data().getBytes(StandardCharsets.UTF_8),
                weResourcedDTO.getNonce().getBytes(StandardCharsets.UTF_8),
                weResourcedDTO.getCiphertext());
        WxPayBackDTO wxPayBackDTO = null;
        try {
            wxPayBackDTO = objectMapper.readValue(decryptedData, WxPayBackDTO.class);
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "微信回调信息解密失败");
        }
        return wxPayBackDTO;
    }

    /**
     * 查询支付状态
     */
    public WxPayBackDTO queryPayStatus(Long orderId) {
        String reqUrl = WX_PAY_QUERY_URL + orderId + "?mchid=" + wxProperties.getMchId();
        String signUrl = WX_PAY_QUERY_STATUS_URL + orderId + "?mchid=" + wxProperties.getMchId();
        Map<String, String> headerMap = new HashMap<>();
        // 获取签名 忽略null值
        try {
            String signature = wxSignature.signature(WxSignatureType.QUERY, MethodType.GET, signUrl, null);
            headerMap.put(AUTHORIZATION, signature);
            headerMap.put(ACCEPT, APPLICATION_JSON);
            String res = HttpClientUtil.doGet(reqUrl, null, headerMap);
            return objectMapper.readValue(res, WxPayBackDTO.class);
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "查询支付状态解析失败" + e);
        }
    }

    /**
     * 退款申请
     */
    public WxPayRefundBackDTO refund(WxRefundApplyDTO wxRefundApplyDTO) {
        Map<String, String> headerMap = new HashMap<>();
        // 获取签名 忽略null值
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String refundBody = objectMapper.writeValueAsString(wxRefundApplyDTO);
            String signature = wxSignature.signature(WxSignatureType.BODY, MethodType.POST, WX_PAY_APPLY_URL, refundBody);
            headerMap.put(AUTHORIZATION, signature);
            headerMap.put(ACCEPT, APPLICATION_JSON);
            headerMap.put(CONTENT_TYPE, APPLICATION_JSON);
            String res = HttpClientUtil.doPostJson(WX_PAY_REFUND_URL, refundBody, headerMap);
            return objectMapper.readValue(res, WxPayRefundBackDTO.class);
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "退款回执信息解析失败" + e);
        }
    }

    /**
     * 退款查询
     */
    public WxPayRefundQueryDTO refundQuery(String outRefundNo) {
        String reqUrl = WX_PAY_REFUND_RES_QUERY_URL + outRefundNo;
        String signUrl = WX_PAY_REFUND_QUERY_URL + outRefundNo;
        Map<String, String> headerMap = new HashMap<>();
        // 获取签名 忽略null值
        try {
            String signature = wxSignature.signature(WxSignatureType.PATH, MethodType.GET, signUrl, null);
            headerMap.put(AUTHORIZATION, signature);
            headerMap.put(ACCEPT, APPLICATION_JSON);
            String res = HttpClientUtil.doGet(reqUrl, null, headerMap);
            return objectMapper.readValue(res, WxPayRefundQueryDTO.class);
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "查询退款信息解析失败" + e);
        }
    }

    /**
     * 获取账单下载链接
     *
     * @param queryDate 账单查询日期 yyyy-MM-DD
     */
    public WxBillDTO billQuery(String queryDate) {
        String reqUrl = WX_PAY_BILL_QUERY_URL_COMPLETE + "?bill_date=" + queryDate;
        String signUrl = WX_PAY_BILL_QUERY_URL + "?bill_date=" + queryDate;
        Map<String, String> headerMap = new HashMap<>();
        // 获取签名 忽略null值
        try {
            String signature = wxSignature.signature(WxSignatureType.QUERY, MethodType.GET, signUrl, null);
            headerMap.put(AUTHORIZATION, signature);
            headerMap.put(ACCEPT, APPLICATION_JSON);
            String res = HttpClientUtil.doGet(reqUrl, null, headerMap);
            Map<String, String> map = objectMapper.readValue(res, Map.class);
            if (WX_PAY_BILL_ERROR_CODE.contains(map.get("code"))) {
                return null;
            }
            return objectMapper.readValue(res, WxBillDTO.class);
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "查询交易订单异常" + e);
        }
    }

    /**
     * 账单下载
     *
     * @param downloadUrl 查询返回的下载地址
     * @return 返回账单csv数据
     */
    public String billDownload(String downloadUrl) {
        String signUrl = downloadUrl.replace(WX_PAY_URL, "");
        Map<String, String> headerMap = new HashMap<>();
        // 获取签名 忽略null值
        String signature = wxSignature.signature(WxSignatureType.QUERY, MethodType.GET, signUrl, null);
        headerMap.put(AUTHORIZATION, signature);
        headerMap.put(ACCEPT, APPLICATION_JSON);
        return HttpClientUtil.doGet(downloadUrl, null, headerMap);
    }
}
