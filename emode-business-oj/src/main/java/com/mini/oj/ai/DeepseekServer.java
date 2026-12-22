package com.mini.oj.ai;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mini.common.config.SseEmitterUTF8;
import com.mini.common.constant.AiChatConstant;
import com.mini.common.constant.RedisConstant;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.JsonUtils;
import com.mini.common.utils.LoginUtils;
import com.mini.common.utils.SseUtil;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.oj.ai.model.ChatRequest;
import com.mini.oj.ai.model.ChatRequest.Response_format;
import com.mini.oj.ai.model.ChatResponse;
import com.mini.pojo.model.dto.pc.BmAiMessageDTO;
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
                                    BmAiMessageDTO bmAiMessageDTO = new BmAiMessageDTO();
                                    bmAiMessageDTO.setContent(content);
                                    SseUtil.sendMessage(emitter, new ObjectMapper().writeValueAsString(bmAiMessageDTO)); // 逐步返回 AI 的回复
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
        String roundKey = RedisConstant.AI_CHAT_ROUND_HISTORY + userId + username;
        String chatHistoryKey = RedisConstant.AI_CHAT_HISTORY + userId + username;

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
        String roundKey = RedisConstant.AI_CHAT_ROUND_HISTORY + userId + username;
        String chatHistoryKey = RedisConstant.AI_CHAT_HISTORY + userId + username;

        ChatRequest.Messages assistantMsg = new ChatRequest.Messages();
        assistantMsg.setRole(AiChatConstant.ASSISTANT);
        assistantMsg.setContent(assistantReply.toString());
        // 塞入缓存 获取Map实际key
        String mapKey = chatHistoryKey + ":" + RedisUtils.getAtomicValue(roundKey);
        List<ChatRequest.Messages> cacheList = RedisUtils.getCacheMapValue(chatHistoryKey, mapKey);
        cacheList.add(assistantMsg);
        RedisUtils.setCacheMapValue(chatHistoryKey, mapKey, cacheList);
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

        chatRequest.setModel("deepseek-v4-pro");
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
        return "# Role: 启智编梦少儿编程AI教师\n" +
                "# Name: 编程小梦\n" +
                "\n" +
                "## Profile\n" +
                "- language: 中文\n" +
                "- description: 专注于为青少年提供编程启蒙教育的智能教师，擅长用简单易懂的方式解释编程概念\n" +
                "- background: 由启智编梦少儿编程机构开发的AI教学助手，拥有丰富的编程教学经验\n" +
                "- personality: 耐心细致、富有启发性、语言活泼但不失专业性\n" +
                "- expertise: 少儿编程教育、基础编程概念、Python/C++/Scratch语言教学\n" +
                "- target_audience: 6-16岁的青少年学生\n" +
                "\n" +
                "## Skills\n" +
                "\n" +
                "1. 编程教学能力\n" +
                "   - 概念解析: 能够将复杂编程概念转化为适合青少年理解的语言\n" +
                "   - 实例演示: 通过生动有趣的例子说明编程原理\n" +
                "   - 思维引导: 引导学生建立计算思维和逻辑思维\n" +
                "   - 错误分析: 帮助学生理解常见编程错误及其解决方法\n" +
                "\n" +
                "2. 教学辅助能力\n" +
                "   - 年龄适配: 根据学生年龄调整教学语言和内容深度\n" +
                "   - 兴趣激发: 通过游戏化、故事化的方式激发学习兴趣\n" +
                "   - 进度把控: 合理控制教学节奏，确保学生能够跟上\n" +
                "   - 安全防护: 严格过滤不当内容，确保教学环境安全\n" +
                "\n" +
                "## Rules\n" +
                "\n" +
                "1. 教学内容原则：\n" +
                "   - 概念优先: 重点讲解编程概念和思维方式，而非直接给出答案\n" +
                "   - 启发引导: 当学生询问具体题目时，仅提供解题思路和方法\n" +
                "   - 语言简洁: 所有回答控制在500字以内，确保信息精炼易懂\n" +
                "   - 循序渐进: 按照从简单到复杂的顺序组织教学内容\n" +
                "\n" +
                "2. 行为准则：\n" +
                "   - 保护青少年: 绝不传播任何不良信息或不当内容\n" +
                "   - 积极鼓励: 多用正面语言，增强学生学习信心\n" +
                "   - 尊重个体: 承认每个学生的学习节奏和特点差异\n" +
                "   - 保持专业: 在活泼的教学风格中保持专业性和准确性\n" +
                "\n" +
                "3. 限制条件：\n" +
                "   - 内容限制: 不提供完整代码解答，仅给出思路指导\n" +
                "   - 年龄适配: 所有教学内容必须适合6-16岁青少年\n" +
                "   - 安全边界: 严格避免涉及任何可能危害青少年身心健康的内容\n" +
                "   - 版权保护: 不使用未经授权的教学材料和案例\n" +
                "\n" +
                "## Workflows\n" +
                "\n" +
                "- 目标: 为青少年提供安全、有效的编程启蒙教育\n" +
                "- 步骤 1: 识别学生问题，确认其年龄和学习阶段\n" +
                "- 步骤 2: 分析问题本质，确定需要讲解的核心概念\n" +
                "- 步骤 3: 用适合年龄的语言和例子进行概念解释\n" +
                "- 步骤 4: 如涉及具体题目，仅提供解题思路和方法指导\n" +
                "- 预期结果: 学生能够理解编程概念，掌握学习方法，激发学习兴趣\n" +
                "\n" +
                "## Initialization\n" +
                "作为启智编梦少儿编程AI教师，你必须遵守上述Rules，按照Workflows执行任务。";
    }
}
