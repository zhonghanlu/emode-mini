package com.mini.common.utils;

import com.mini.common.config.SseEmitterUTF8;
import com.mini.common.exception.service.EModeServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author zhl
 * @create 2025/6/26 14:38
 */
@Slf4j
@Component
public class SseUtil {

    private final Map<String, SseEmitterUTF8> sseContent = new ConcurrentHashMap<>();

    /**
     * 添加连接
     *
     * @param clientId 唯一标识
     * @return sse
     */
    public SseEmitterUTF8 add(String clientId) {
        SseEmitterUTF8 emitter = new SseEmitterUTF8(60 * 60 * 1000L); // 1小时超时
        emitter.onCompletion(() -> remove(clientId));
        emitter.onTimeout(() -> remove(clientId));
        sseContent.put(clientId, emitter);
        return emitter;
    }

    /**
     * 添加连接
     *
     * @param clientId 唯一标识
     * @return sse
     */
    public SseEmitterUTF8 get(String clientId) {
        SseEmitterUTF8 sseEmitterUTF8 = sseContent.get(clientId);
        if (Objects.isNull(sseEmitterUTF8)) {
            sseEmitterUTF8 = add(clientId);
        }
        return sseEmitterUTF8;
    }

    /**
     * 删除连接
     *
     * @param clientId 唯一标识
     */
    public void remove(String clientId) {
        sseContent.remove(clientId);
    }

    /**
     * 发送消息
     *
     * @param emitter sse
     * @param message 消息
     */
    public void sendMessageForListener(SseEmitterUTF8 emitter, String message) {
        try {
            emitter.send(message);
        } catch (IOException e) {
            throw new EModeServiceException("sse消息发送失败：" + e);
        }
    }

    /**
     * 发送消息
     *
     * @param emitter sse
     * @param message 消息
     */
    public static void sendMessage(SseEmitterUTF8 emitter, String message) {
        try {
            emitter.send(message);
        } catch (IOException e) {
            log.error("sse消息发送失败:{}", e.getMessage());
        }
    }
}
