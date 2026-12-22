package com.emode.plugin.ai.constant;

/**
 * @author zhl
 * @create 2025/1/14 14:20
 */
public final class AiChatConstant {

    private AiChatConstant() {
    }

    // ai回答角色
    public static final String ASSISTANT = "assistant";

    // 用户提问角色
    public static final String USER = "user";

    // ai回答前缀
    public static final String BACK_PREFIX = "data: ";

    // 多轮对话缓存前缀
    public static final String HISTORY_PREFIX = "ai_chat_history:";

    // 多轮对话轮次前缀
    public static final String ROUND_PREFIX = "ai_chat_round_history:";

}
