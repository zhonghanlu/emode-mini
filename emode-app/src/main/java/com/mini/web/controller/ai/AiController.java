package com.mini.web.controller.ai;

import com.mini.base.service.ISysConfigService;
import com.mini.common.annotation.RateLimiter;
import com.mini.common.config.SseEmitterUTF8;
import com.mini.common.enums.LimitType;
import com.mini.oj.ai.DeepseekServer;
import com.mini.pojo.model.request.oj.ai.AiChatRequest;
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
@RequestMapping("/bm-ai")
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
        int limitSize = Integer.parseInt(Objects.isNull(sysConfigService.searchByKey(AI_CHAT_LIMIT_SIZE)) ? "5" : sysConfigService.searchByKey(AI_CHAT_LIMIT_SIZE));
        deepseekServer.streamChat(request.getMessage(), limitSize, emitter);
        return emitter;
    }

}
