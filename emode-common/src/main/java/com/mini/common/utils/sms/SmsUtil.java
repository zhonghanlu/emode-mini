package com.mini.common.utils.sms;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mini.common.config.properties.SmsProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * @author zhl
 * @create 2025/7/28 16:31
 * @decription 短信工具类
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SmsUtil {

    private Client client; // 阿里云短信服务客户端实例

    private final SmsProperties smsProperties;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 创建客户端
     */
    public void buildClient() {
        // 创建阿里云短信服务客户端实例
        try {
            if (Objects.isNull(client)) {
                Config config = new Config();
                config.setAccessKeyId(smsProperties.getAccessKeyId())
                        .setAccessKeySecret(smsProperties.getAccessKeySecret())
                        .setEndpoint("dysmsapi.aliyuncs.com");
                this.client = new Client(config);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 发送短信
     *
     * @param phoneNumber   接收短信的手机号码
     * @param signName      短信签名名称
     * @param templateCode  短信模板ID
     * @param templateParam 短信模板参数
     */
    public void sendSms(String phoneNumber, String signName, String templateCode, Map<String, String> templateParam) {
        // 校验手机号是否为正确手机号
        if (!PhoneNumberUtil.isValidPhoneNumber(phoneNumber)) {
            log.error("手机号格式错误:{}", phoneNumber);
            return;
        }

        // 暂未开启短信服务
        if (!smsProperties.isEnabled()) {
            return;
        }

        // 创建客户端
        buildClient();

        SendSmsResponse response = null;
        try {
            SendSmsRequest request = new SendSmsRequest();
            request.setPhoneNumbers(phoneNumber);
            request.setSignName(signName);
            request.setTemplateCode(templateCode);
            request.setTemplateParam(objectMapper.writeValueAsString(templateParam));
            // 调用API发送短信
            response = client.sendSms(request);
        } catch (Exception e) {
            // 处理异常情况
            log.error("发送短信失败:{}", e.getMessage());
        }

        // 参数回执，便于后续操作，入库或记录
        if (response != null && response.getBody().getCode().equals("OK")) {
            // 发送成功
            log.info("发送短信成功");
        } else {
            // 发送失败
            log.error("发送短信失败:{}", response.getBody().getMessage());
        }
    }

}
