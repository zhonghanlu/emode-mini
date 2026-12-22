package com.emode.plugin.ai.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * AI 对话请求
 */
@Data
public class AiChatRequest {

    @Schema(title = "消息体")
    private String message;
}
