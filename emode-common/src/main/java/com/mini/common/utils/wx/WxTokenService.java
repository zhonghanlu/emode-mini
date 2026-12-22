package com.mini.common.utils.wx;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.RedisConstant;
import com.mini.common.constant.WxConstant;
import com.mini.common.enums.WxType;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.http.HttpClientUtil;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.common.utils.wx.model.BmWxAccessTokenDTO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zhl
 * @create 2025/6/19 17:14
 */
@Component
@RequiredArgsConstructor
public class WxTokenService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取Access_token
     * @param appId appid归属
     * @param secret 对应秘钥
     * @param wxType token请求类型
     * @return access_token
     */
    public BmWxAccessTokenDTO getBmWxAccessTokenDTO(String appId, String secret, WxType wxType) {
        String wxAccessTokenKey = RedisConstant.WX_ACCESS_TOKEN + wxType + ":" + appId;
        // 获取缓存内容
        String accessToken = RedisUtils.getCacheObject(wxAccessTokenKey);
        if (StringUtils.isNotBlank(accessToken)) {
            BmWxAccessTokenDTO bmWxAccessTokenDTO = new BmWxAccessTokenDTO();
            bmWxAccessTokenDTO.setAccess_token(accessToken);
            return bmWxAccessTokenDTO;
        }

        // 获取 access_token
        Map<String, String> dataMap = new HashMap<>();
        dataMap.put(WxConstant.PARAMS_APP_ID, appId);
        dataMap.put(WxConstant.PARAMS_SECRET, secret);
        dataMap.put(WxConstant.PARAMS_GRANT_TYPE, WxConstant.VALUE_GRANT_TOKEN_TYPE);

        // 远程获取 access_token
        String res = HttpClientUtil.doGet(WxConstant.WX_ACCESS_TOKEN_URL, dataMap);

        BmWxAccessTokenDTO bmWxAccessTokenDTO = null;

        try {
            bmWxAccessTokenDTO = objectMapper.readValue(res, BmWxAccessTokenDTO.class);
            // 键入缓存，缓存一小时
            RedisUtils.setCacheObject(wxAccessTokenKey, bmWxAccessTokenDTO.getAccess_token(), Duration.ofSeconds(3600));
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "获取 access_token 失败" + e.getMessage());
        }
        return bmWxAccessTokenDTO;
    }

}
