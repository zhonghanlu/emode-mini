package com.emode.common.utils.http;

import com.emode.common.constant.ErrorCodeConstant;
import com.emode.common.exception.service.EModeServiceException;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhonghanlu
 * @Date 2025年2月26日16:20:57
 */
public class HttpClientUtil {

    private static final Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);
    private static final CloseableHttpClient httpClient = HttpClients.createDefault();

    private HttpClientUtil() {
        // 私有构造函数，防止实例化
    }

    private static void closeResources(CloseableHttpResponse response) {
        try {
            if (response != null) {
                response.close();
            }
        } catch (IOException e) {
            logger.error("Error closing response", e);
        }
    }

    public static String doGet(String url, Map<String, String> param) {
        return doGet(url, param, null);
    }

    public static String doGet(String url, Map<String, String> param, Map<String, String> heads) {
        CloseableHttpResponse response = null;
        try {
            URIBuilder builder = new URIBuilder(url);
            if (param != null) {
                for (Map.Entry<String, String> entry : param.entrySet()) {
                    builder.addParameter(entry.getKey(), entry.getValue());
                }
            }
            URI uri = builder.build();
            HttpGet httpGet = new HttpGet(uri);
            setHeader(httpGet, heads);
            response = httpClient.execute(httpGet);
            return handleResponse(response);
        } catch (Exception e) {
            logger.error("Error executing GET request to URL: {}", url);
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "GET请求失败" + e.getMessage());
        } finally {
            closeResources(response);
        }
    }

    public static String doGet2(String url, Map<String, String> param, String slipersAuth) {
        Map<String, String> headers = null;
        if (StringUtils.isNotBlank(slipersAuth)) {
            Map<String, String> map = new HashMap<>();
            map.put("Authorization", slipersAuth);
            headers = map;
        }
        return doGet(url, param, headers);
    }

    public static String doGetBuffer(String url, Map<String, String> param) {
        return doGet(url, param, null);
    }

    private static void setHeader(HttpRequestBase httpRequestBase, Map<String, String> header) {
        if (header != null && !header.isEmpty()) {
            for (Map.Entry<String, String> entry : header.entrySet()) {
                httpRequestBase.setHeader(entry.getKey(), entry.getValue());
            }
        }
    }

    public static String doPost(String url, Map<String, String> param) {
        return doPost(url, param, null);
    }

    public static String doPost(String url, MultipartFile file, Map<String, String> param) {
        return doPost(url, param, null);
    }

    public static String doPost(String url, Map<String, String> param, Map<String, String> heads) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(url);
            if (param != null) {
                List<NameValuePair> paramList = new ArrayList<>();
                for (Map.Entry<String, String> entry : param.entrySet()) {
                    paramList.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
                }
                UrlEncodedFormEntity entity = new UrlEncodedFormEntity(paramList);
                httpPost.setEntity(entity);
            }
            setHeader(httpPost, heads);
            response = httpClient.execute(httpPost);
            return handleResponse(response);
        } catch (Exception e) {
            logger.error("Error executing POST request to URL: {}", url);
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "POST请求失败" + e);
        } finally {
            closeResources(response);
        }
    }

    public static String doPostJson(String url, String json) {
        return doPostJson(url, json, null);
    }

    public static String doPostJson(String url, String json, Map<String, String> heads) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(url);
            StringEntity entity = new StringEntity(json, ContentType.APPLICATION_JSON);
            httpPost.setEntity(entity);
            setHeader(httpPost, heads);
            response = httpClient.execute(httpPost);
            return handleResponse(response);
        } catch (Exception e) {
            logger.error("Error executing POST JSON request to URL: {}", url);
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "POST JSON" + e.getMessage());
        } finally {
            closeResources(response);
        }
    }

    private static String handleResponse(CloseableHttpResponse response) throws IOException {
        return EntityUtils.toString(response.getEntity(), "UTF-8");
//        if (response.getStatusLine().getStatusCode() == 200) {
//                return EntityUtils.toString(response.getEntity(), "UTF-8");
//        } else {
//            String errorMessage = EntityUtils.toString(response.getEntity(), "UTF-8");
//            logger.error("Request failed with status code: {} and message: {}", response.getStatusLine().getStatusCode(), errorMessage);
//            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "请求失败，状态码：" + response.getStatusLine().getStatusCode() + ", 消息：" + errorMessage);
//        }
    }

    public static void shutdown() {
        try {
            httpClient.close();
        } catch (IOException e) {
            logger.error("Error closing HttpClient", e);
        }
    }
}
