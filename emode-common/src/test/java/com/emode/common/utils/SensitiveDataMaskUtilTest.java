package com.emode.common.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 操作日志敏感字段脱敏工具测试
 */
class SensitiveDataMaskUtilTest {

    @Test
    @DisplayName("空字符串与 null 原样返回")
    void shouldReturnOriginalWhenEmpty() {
        assertThat(SensitiveDataMaskUtil.desensitizeJson(null)).isNull();
        assertThat(SensitiveDataMaskUtil.desensitizeJson("")).isEmpty();
    }

    @Test
    @DisplayName("按字段类型复用 DesensitizedUtil 脱敏敏感字段")
    void shouldMaskSensitiveFields() {
        String json = "{\"username\":\"admin\",\"password\":\"123456\",\"oldPassword\":\"abcdef\","
                + "\"phone\":\"13812345678\",\"email\":\"zhangsan@example.com\","
                + "\"idCard\":\"110101199001011234\",\"bankCard\":\"6222020200112233445\",\"remark\":\"ok\"}";

        String masked = SensitiveDataMaskUtil.desensitizeJson(json);

        assertThat(masked)
                .contains("\"username\":\"admin\"")
                .contains("\"password\":\"******\"")
                .contains("\"oldPassword\":\"******\"")
                .contains("\"phone\":\"138****5678\"")
                .contains("\"email\":\"z*******@example.com\"")
                .contains("\"idCard\":\"110*************34\"")
                .contains("\"bankCard\":\"6222 **** **** *** 3445\"")
                .contains("\"remark\":\"ok\"");
    }

    @Test
    @DisplayName("非标准格式的敏感值回退为等长全掩码")
    void shouldFallbackToFullMaskWhenFormatInvalid() {
        String masked = SensitiveDataMaskUtil.desensitizeJson("{\"phone\":\"12345\",\"email\":\"abc\"}");
        assertThat(masked).isEqualTo("{\"phone\":\"*****\",\"email\":\"***\"}");
    }

    @Test
    @DisplayName("下划线与短横线命名的字段同样识别")
    void shouldRecognizeSnakeAndKebabFieldNames() {
        String masked = SensitiveDataMaskUtil.desensitizeJson(
                "{\"new_password\":\"123456\",\"access-key\":\"my-secret-key\"}");
        assertThat(masked).isEqualTo("{\"new_password\":\"******\",\"access-key\":\"*************\"}");
    }
}
