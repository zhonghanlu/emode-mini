package com.emode.plugin.ai.controller;

import com.emode.base.service.ISysConfigService;
import com.emode.common.annotation.RateLimiter;
import com.emode.plugin.ai.sse.SseEmitterUTF8;
import com.emode.common.enums.LimitType;
import com.emode.plugin.ai.service.DeepseekServer;
import com.emode.plugin.ai.model.AiChatRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * @author zhl
 * @create 2025/1/13 14:21
 */
@Tag(name = "ai对话", description = "ai对话")
@Slf4j
@Validated
@RestController
@RequestMapping("/plugin/ai")
@RequiredArgsConstructor
public class AiController {

    private final DeepseekServer deepseekServer;

    private final ISysConfigService sysConfigService;

    private static final String AI_CHAT_LIMIT_SIZE = "ai_chat_limit_size";

    @RateLimiter(key = "ai_chat:", time = 30, count = 5, limitType = LimitType.IP)
    @Operation(summary = "基础对话")
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitterUTF8 chat(@RequestBody() AiChatRequest request) {
        SseEmitterUTF8 emitter = new SseEmitterUTF8(180_000L);
        String limitConfig = sysConfigService.searchByKey(AI_CHAT_LIMIT_SIZE);
        int limitSize;
        try {
            limitSize = Integer.parseInt(Objects.isNull(limitConfig) ? "5" : limitConfig);
        } catch (NumberFormatException e) {
            limitSize = 5;
        }
        deepseekServer.streamChat(request.getMessage(), limitSize, emitter);
        return emitter;
    }

}
