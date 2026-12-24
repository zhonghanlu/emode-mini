package com.emode.core.config.filter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * XSS 清洗工具：移除危险标签、事件属性与危险协议，保留普通文本与安全 HTML
 *
 * @author zhl
 */
public class XssCleanUtil {

    /**
     * 成对出现的危险标签（连同内容一起移除）
     */
    private static final Pattern DANGEROUS_TAG_BLOCK = Pattern.compile(
            "(?is)<\\s*(script|style|iframe|object|embed|form|svg|math)\\b[^>]*>.*?<\\s*/\\s*\\1\\s*>");

    /**
     * 单个危险标签（自闭合或缺失闭合）
     */
    private static final Pattern DANGEROUS_TAG = Pattern.compile(
            "(?is)<\\s*/?\\s*(script|style|iframe|object|embed|form|svg|math|link|meta|base)\\b[^>]*>");

    /**
     * onxxx 事件属性
     */
    private static final Pattern EVENT_HANDLER = Pattern.compile(
            "(?is)\\s+on[a-z]{3,}\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)");

    /**
     * href/src 等属性中的 javascript/vbscript/data:text/html 协议
     */
    private static final Pattern DANGEROUS_PROTOCOL = Pattern.compile(
            "(?is)(href|src|xlink:href|action|formaction)\\s*=\\s*"
                    + "(?:\"\\s*(?:javascript|vbscript|data\\s*:\\s*text/html)[^\"]*\""
                    + "|'\\s*(?:javascript|vbscript|data\\s*:\\s*text/html)[^']*'"
                    + "|(?:javascript|vbscript|data\\s*:\\s*text/html)[^\\s>]*)");

    /**
     * XSS 特征关键字
     */
    private static final String[] XSS_KEYWORDS = {
            "<",
            "\\u003c",
            "javascript:",
            "vbscript:",
            "data:text/html",
            "data&#58;",
            "onerror=",
            "onload=",
            "onclick="
    };

    private XssCleanUtil() {
    }

    /**
     * 快速判断是否可能包含 XSS 特征，避免对普通请求做多余处理
     */
    public static boolean containsPotentialXss(String value) {
        if (StringUtils.isEmpty(value)) {
            return false;
        }
        String lowerValue = value.toLowerCase(Locale.ROOT);
        for (String keyword : XSS_KEYWORDS) {
            if (lowerValue.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 清洗文本
     */
    public static String clean(String value) {
        if (!containsPotentialXss(value)) {
            return value;
        }
        String cleaned = DANGEROUS_TAG_BLOCK.matcher(value).replaceAll("");
        cleaned = DANGEROUS_TAG.matcher(cleaned).replaceAll("");
        cleaned = EVENT_HANDLER.matcher(cleaned).replaceAll("");
        return DANGEROUS_PROTOCOL.matcher(cleaned).replaceAll("$1=\"#\"");
    }

    /**
     * 清洗 JSON 中所有字符串值；解析失败时原样返回
     */
    public static String cleanJson(String json, ObjectMapper objectMapper) {
        if (StringUtils.isEmpty(json)) {
            return json;
        }
        try {
            JsonNode root = objectMapper.readTree(json);
            return objectMapper.writeValueAsString(cleanNode(root));
        } catch (IOException e) {
            return json;
        }
    }

    private static JsonNode cleanNode(JsonNode node) {
        if (Objects.isNull(node)) {
            return null;
        }
        if (node.isTextual()) {
            String original = node.asText();
            String cleaned = clean(original);
            return StringUtils.equals(original, cleaned) ? node : TextNode.valueOf(cleaned);
        }
        if (node.isObject()) {
            ObjectNode result = JsonNodeFactory.instance.objectNode();
            node.fields().forEachRemaining(entry -> result.set(entry.getKey(), cleanNode(entry.getValue())));
            return result;
        }
        if (node.isArray()) {
            ArrayNode result = JsonNodeFactory.instance.arrayNode();
            node.forEach(child -> result.add(cleanNode(child)));
            return result;
        }
        return node;
    }
}
