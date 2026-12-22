package com.emode.common.event;

import com.emode.common.enums.str.MethodType;
import com.emode.common.enums.str.YesOrNo;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志事件
 * 由 core 层的 OptLogAspect 发布，业务/系统层监听后落库，
 * 避免 core 反向依赖 sys-base 模块。
 */
@Data
public class OptLogEvent {

    /**
     * 操作唯一id
     */
    private String requestId;

    /**
     * 用户账户名
     */
    private String username;

    /**
     * 操作ip
     */
    private String optIp;

    /**
     * 操作地址
     */
    private String optAddress;

    /**
     * 浏览器类型
     */
    private String browser;

    /**
     * 操作系统
     */
    private String systemOs;

    /**
     * 操作方法类型
     */
    private MethodType optMethod;

    /**
     * 请求地址
     */
    private String optUrl;

    /**
     * 请求参数
     */
    private String optBody;

    /**
     * 请求状态，yes成功，no失败
     */
    private YesOrNo optStatus;

    /**
     * 操作时间
     */
    private LocalDateTime optTime;
}
