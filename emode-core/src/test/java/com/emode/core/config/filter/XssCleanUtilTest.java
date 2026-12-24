package com.emode.core.config.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * XSS 清洗工具测试
 */
class XssCleanUtilTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("普通文本与安全 HTML 保持不变")
    void shouldKeepSafeTextUnchanged() {
        assertThat(XssCleanUtil.clean(null)).isNull();
        assertThat(XssCleanUtil.clean("普通文本")).isEqualTo("普通文本");
        assertThat(XssCleanUtil.clean("<div>safe</div>")).isEqualTo("<div>safe</div>");
    }

    @Test
    @DisplayName("移除危险标签、事件属性与危险协议")
    void shouldRemoveXssPayloads() {
        assertThat(XssCleanUtil.clean("<script>alert(1)</script>hello")).isEqualTo("hello");
        assertThat(XssCleanUtil.clean("<style>body{}</style><b>ok</b>")).isEqualTo("<b>ok</b>");
        assertThat(XssCleanUtil.clean("<img src=x onerror=alert(1)>")).isEqualTo("<img src=x>");
        assertThat(XssCleanUtil.clean("<a href=\"javascript:alert(1)\">link</a>")).isEqualTo("<a href=\"#\">link</a>");
    }

    @Test
    @DisplayName("识别潜在 XSS 特征")
    void shouldDetectPotentialXss() {
        assertThat(XssCleanUtil.containsPotentialXss(null)).isFalse();
        assertThat(XssCleanUtil.containsPotentialXss("plain text")).isFalse();
        assertThat(XssCleanUtil.containsPotentialXss("<img src=x>")).isTrue();
        assertThat(XssCleanUtil.containsPotentialXss("OnError=alert(1)")).isTrue();
    }

    @Test
    @DisplayName("递归清洗 JSON 字符串值，非法 JSON 原样返回")
    void shouldCleanJsonValues() {
        String json = "{\"title\":\"<script>alert(1)</script>hello\",\"count\":2,"
                + "\"items\":[\"<svg onload=alert(1)>\",\"safe\"]}";

        String cleaned = XssCleanUtil.cleanJson(json, objectMapper);

        assertThat(cleaned)
                .contains("\"title\":\"hello\"")
                .contains("\"count\":2")
                .contains("\"items\":[\"\",\"safe\"]");
        assertThat(XssCleanUtil.cleanJson("{not-json", objectMapper)).isEqualTo("{not-json");
        assertThat(XssCleanUtil.cleanJson(null, objectMapper)).isNull();
    }
}
