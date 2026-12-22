package com.emode.plugin.ai.service;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.emode.plugin.ai.config.DeepseekProperties;
import com.emode.plugin.ai.model.AiMessage;
import com.emode.plugin.ai.sse.SseEmitterUTF8;
import com.emode.plugin.ai.constant.AiChatConstant;
import com.emode.common.exception.service.EModeServiceException;
import com.emode.common.utils.JsonUtils;
import com.emode.common.utils.LoginUtils;
import com.emode.plugin.ai.sse.SseUtil;
import com.emode.common.utils.redis.RedisUtils;
import com.emode.plugin.ai.model.ChatRequest;
import com.emode.plugin.ai.model.ChatRequest.Response_format;
import com.emode.plugin.ai.model.ChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author zhl
 * @create 2025/1/8 13:52
 * @description deepseek 工具类
 * 多轮对话
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeepseekServer {

    // client连接池
    private static final OkHttpClient client = new OkHttpClient().newBuilder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .connectionPool(new ConnectionPool(20, 5, TimeUnit.MINUTES))
            .build();

    // deepseek配置
    private final DeepseekProperties deepseekProperties;

    /**
     * 流式对话
     */
    public void streamChat(String message, Integer limitSize, SseEmitterUTF8 emitter) {
        MediaType mediaType = MediaType.parse("application/json; charset=utf-8");
        Request request = null;

        try {
            // 初始化请求体
            ChatRequest chatRequest = initRequest();

            // 处理多轮会话
            List<ChatRequest.Messages> messagesList = beforeHandlerChat(message, limitSize);
            // 构建ai提示词
            ChatRequest.Messages messages = new ChatRequest.Messages();
            messages.setContent(getAiPrompt());
            messages.setRole("system");
            messagesList.add(messages);

            // 塞入请求内容中
            chatRequest.setMessages(messagesList);
            RequestBody body = RequestBody.create(Objects.requireNonNull(JsonUtils.toJsonString(chatRequest)), mediaType);

            request = new Request.Builder()
                    .url(deepseekProperties.getUrl())
                    .post(body)
                    .addHeader("Content-Type", "application/json; charset=utf-8")
                    .addHeader("Authorization", "Bearer " + deepseekProperties.getApiKey())
                    .build();
        } catch (Exception e) {
            emitter.completeWithError(new EModeServiceException("sse消息发送失败：" + e));
            return;
        }

        // 回写sse
        writeSseResponse(request, emitter);
    }

    /**
     * 返回流式响应
     */
    private void writeSseResponse(Request request, SseEmitterUTF8 emitter) {
        StringBuilder sb = new StringBuilder();
        Long userId = LoginUtils.getUserId();
        String username = LoginUtils.getUsername();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    SseUtil.sendMessage(emitter, "Error: " + response.code());
                    emitter.complete();
                    return;
                }

                // 3. 逐步解析 AI 的流式响应（逐行返回）
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(response.body().byteStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.startsWith(AiChatConstant.BACK_PREFIX)) {
                            String json = line.substring(AiChatConstant.BACK_PREFIX.length());
                            if (!json.equals("[DONE]")) {
                                // 解析 JSON，提取 AI 的回复内容
                                JsonNode node = new ObjectMapper().readTree(json);
                                String content = node.at("/choices/0/delta/content").asText();
                                if (!content.isEmpty() && !"null".equals(content)) {
                                    AiMessage aiMessage = new AiMessage();
                                    aiMessage.setContent(content);
                                    SseUtil.sendMessage(emitter, new ObjectMapper().writeValueAsString(aiMessage)); // 逐步返回 AI 的回复
                                    sb.append(content);
                                }
                            }
                        }
                    }
                } finally {
                    // 多轮会话后置处理
                    afterHandlerChat(userId, username, sb);
                    emitter.complete(); // 流式结束
                }
            }

            @Override
            public void onFailure(Call call, IOException e) {
                log.error("调用DeepSeek API失败", e);
                emitter.completeWithError(e); // 请求失败
            }
        });
    }

    /**
     * 多轮会话前置处理
     */
    private List<ChatRequest.Messages> beforeHandlerChat(String message, Integer limitSize) {
        Long userId = LoginUtils.getUserId();
        String username = LoginUtils.getUsername();
        String roundKey = AiChatConstant.ROUND_PREFIX + userId + username;
        String chatHistoryKey = AiChatConstant.HISTORY_PREFIX + userId + username;

        // map 实际key
        long atomicValue = RedisUtils.getAtomicValue(roundKey);
        if (atomicValue == 0) {
            RedisUtils.incrAtomicValue(roundKey);
        }
        String mapKey = chatHistoryKey + ":" + RedisUtils.getAtomicValue(roundKey);
        List<ChatRequest.Messages> messagesList = RedisUtils.getCacheMapValue(chatHistoryKey, mapKey);

        // 如果为空赋值一个空的数据
        if (CollectionUtils.isEmpty(messagesList)) {
            messagesList = new ArrayList<>();
        }

        // 判断此时聊天轮数，超过5轮重置
        int size = messagesList.size();
        Map<String, List<ChatRequest.Messages>> roleMap = messagesList.stream().collect(Collectors.groupingBy(ChatRequest.Messages::getRole));
        int assistantSize = Objects.isNull(roleMap.get(AiChatConstant.ASSISTANT)) ? 0 : roleMap.get(AiChatConstant.ASSISTANT).size();
        int userSize = Objects.isNull(roleMap.get(AiChatConstant.USER)) ? 0 : roleMap.get(AiChatConstant.USER).size();
        if (size >= limitSize * 2 && (assistantSize >= limitSize && userSize >= limitSize)) {
            messagesList = new ArrayList<>();
            // 总轮数+1
            RedisUtils.incrAtomicValue(roundKey);
        }

        // 不超过5轮塞入信息
        ChatRequest.Messages assistantMsg = new ChatRequest.Messages();
        assistantMsg.setRole(AiChatConstant.USER);
        assistantMsg.setContent(message);
        messagesList.add(assistantMsg);
        // 键入缓存 获取map 实际key
        mapKey = chatHistoryKey + ":" + RedisUtils.getAtomicValue(roundKey);
        RedisUtils.setCacheMapValue(chatHistoryKey, mapKey, messagesList);
        // 设置全部消息记录过期 30天
        RedisUtils.expire(chatHistoryKey, Duration.ofDays(30));
        return messagesList;
    }

    /**
     * 多轮会话后置处理
     */
    private void afterHandlerChat(Long userId, String username, StringBuilder assistantReply) {
        String roundKey = AiChatConstant.ROUND_PREFIX + userId + username;
        String chatHistoryKey = AiChatConstant.HISTORY_PREFIX + userId + username;

        ChatRequest.Messages assistantMsg = new ChatRequest.Messages();
        assistantMsg.setRole(AiChatConstant.ASSISTANT);
        assistantMsg.setContent(assistantReply.toString());
        // 塞入缓存 获取Map实际key
        String mapKey = chatHistoryKey + ":" + RedisUtils.getAtomicValue(roundKey);
        List<ChatRequest.Messages> cacheList = RedisUtils.getCacheMapValue(chatHistoryKey, mapKey);
        if (cacheList == null) {
            cacheList = new ArrayList<>();
        }
        cacheList.add(assistantMsg);
        RedisUtils.setCacheMapValue(chatHistoryKey, mapKey, cacheList);
        RedisUtils.expire(chatHistoryKey, Duration.ofDays(30));
    }

    /**
     * 刷入数据
     */
    private void handleChatResponse(String line, OutputStream outputStream, StringBuilder assistantReply) throws IOException {
        if (isJson(line)) {
            ChatResponse chatResponse = JSONUtil.toBean(line, ChatResponse.class);
            List<ChatResponse.Choices> choicesList = chatResponse.getChoices();
            if (CollectionUtils.isNotEmpty(choicesList)) {
                ChatResponse.Choices message = choicesList.get(0);
                if (Objects.nonNull(message) && Objects.nonNull(message.getDelta())) {
                    String content = message.getDelta().getContent();
                    if (Objects.nonNull(content)) {
                        outputStream.write(content.getBytes());
                        outputStream.flush();
                        assistantReply.append(content);
                    }
                }
            }
        }
    }


    /**
     * 初始化请求参数
     */
    private ChatRequest initRequest() {
        ChatRequest chatRequest = new ChatRequest();

        chatRequest.setModel(deepseekProperties.getModel());
        chatRequest.setThinking(ChatRequest.Thinking.builder().type("disabled").build());
        chatRequest.setFrequency_penalty(0);
        chatRequest.setMax_tokens(4096);
        chatRequest.setPresence_penalty(0);

        Response_format responseFormat = new Response_format();
        responseFormat.setType("text");
        chatRequest.setResponse_format(responseFormat);

        chatRequest.setStream(true); // 设置为流式响应
        chatRequest.setTemperature(1);
        chatRequest.setTop_p(1);
        return chatRequest;
    }

    /**
     * 判断文件是否为json
     */
    public boolean isJson(String input) {
        try {
            // 使用ObjectMapper的readValue方法尝试解析字符串，若成功则为合法的json
            new ObjectMapper().readValue(input, Object.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private String getAiPrompt() {
        return "你是一个乐于助人的智能助手，请用简洁、准确、友好的中文回答用户的问题。";
    }
}
