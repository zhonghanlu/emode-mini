package com.emode.plugin.judge;

import com.emode.common.constant.ErrorCodeConstant;
import com.emode.common.exception.service.EModeServiceException;
import com.emode.common.utils.JsonUtils;
import com.emode.common.utils.http.HttpClientUtil;
import com.emode.common.utils.http.HttpUtil;
import com.emode.plugin.judge.config.GoJudgeProperties;
import com.emode.plugin.judge.model.GoJudgeParam;
import com.emode.plugin.judge.model.GoJudgeResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * go-judge 通用客户端
 * <p>
 * 仅封装 /run 与 /file 接口，不包含任何业务判题逻辑，业务项目可在此基础上扩展。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GoJudgeClient {

    private final GoJudgeProperties properties;

    /**
     * 执行单个 go-judge 请求
     * <p>
     * 编译与运行使用同一接口，由调用方根据语言配置构造 args/copyIn/limits。
     */
    public List<GoJudgeResponse> run(GoJudgeParam param) {
        if (StringUtils.isBlank(properties.getUrl())) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "go-judge 服务地址未配置");
        }
        if (param.getCpuLimit() == null) {
            param.setCpuLimit(properties.getDefaultCpuLimit());
        }
        if (param.getMemoryLimit() == null) {
            param.setMemoryLimit(properties.getDefaultMemoryLimit());
        }
        if (param.getProcLimit() == null) {
            param.setProcLimit(properties.getDefaultProcLimit());
        }
        Map<String, Object> body = new HashMap<>(2);
        body.put("cmd", Collections.singletonList(param));
        String json = HttpClientUtil.doPostJson(trimUrl() + "/run", JsonUtils.toJsonString(body));
        List<GoJudgeResponse> result = JsonUtils.parseObject(json, new TypeReference<List<GoJudgeResponse>>() {
        });
        return result == null ? Collections.emptyList() : result;
    }

    /**
     * 删除 go-judge 缓存文件
     */
    public void deleteFile(String fileId) {
        if (StringUtils.isBlank(fileId) || StringUtils.isBlank(properties.getUrl())) {
            return;
        }
        try {
            HttpUtil.get(trimUrl() + "/file/" + fileId);
        } catch (Exception e) {
            log.warn("删除 go-judge 缓存文件失败, fileId: {}, error: {}", fileId, e.getMessage());
        }
    }

    private String trimUrl() {
        String url = properties.getUrl();
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
