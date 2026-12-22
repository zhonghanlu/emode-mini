package com.emode.plugin.sms;

import lombok.Data;

@Data
public class SmsRequest {
    private String phoneNumber; // 必填
    private String signName;    // 必填
    private String templateCode; // 必填
    private String templateParam; // 可选
}
