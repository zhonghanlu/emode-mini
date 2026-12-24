package com.emode.common.utils;

import com.emode.common.enums.DesensitizationTypeEnum;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 操作日志等场景的 JSON 敏感字段脱敏工具，脱敏规则复用 {@link DesensitizedUtil}
 *
 * @author zhl
 */
public class SensitiveDataMaskUtil {

    /**
     * JSON 字符串字段
     */
    private static final Pattern JSON_FIELD_PATTERN = Pattern.compile(
            "\"([a-zA-Z0-9_-]+)\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

    /**
     * 敏感字段与脱敏类型映射
     */
    private static final Map<String, DesensitizationTypeEnum> SENSITIVE_FIELD_TYPE_MAP = new HashMap<>();

    static {
        register(DesensitizationTypeEnum.PASSWORD,
                "password", "passwd", "pwd", "oldPassword", "newPassword", "verifyPassword", "confirmPassword",
                "secret", "secretKey", "accessKey", "apiKey", "privateKey", "token", "tokenId", "authorization",
                "sm4Key", "sm4Iv");
        register(DesensitizationTypeEnum.MOBILE_PHONE, "phone", "phoneNumber", "mobile", "telephone");
        register(DesensitizationTypeEnum.EMAIL, "email", "mail");
        register(DesensitizationTypeEnum.ID_CARD, "idCard", "idNo", "identityCard");
        register(DesensitizationTypeEnum.BANK_CARD, "bankCard", "cardNo");
    }

    private SensitiveDataMaskUtil() {
    }

    /**
     * 对 JSON 字符串中的敏感字段做脱敏
     */
    public static String desensitizeJson(String json) {
        if (StringUtils.isEmpty(json)) {
            return json;
        }

        Matcher matcher = JSON_FIELD_PATTERN.matcher(json);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            String fieldName = matcher.group(1);
            DesensitizationTypeEnum type = SENSITIVE_FIELD_TYPE_MAP.get(normalizeFieldName(fieldName));
            String replacement = Objects.isNull(type)
                    ? matcher.group()
                    : "\"" + fieldName + "\":\"" + desensitize(matcher.group(2), type) + "\"";
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    private static void register(DesensitizationTypeEnum type, String... fieldNames) {
        for (String fieldName : fieldNames) {
            SENSITIVE_FIELD_TYPE_MAP.put(normalizeFieldName(fieldName), type);
        }
    }

    private static String normalizeFieldName(String fieldName) {
        return fieldName.replace("_", "").replace("-", "").toLowerCase(Locale.ROOT);
    }

    private static String desensitize(String value, DesensitizationTypeEnum type) {
        String masked = maskByType(value, type);
        // 非标准格式无法按规则脱敏时，退化为全量掩码，避免敏感值明文落库
        return StringUtils.equals(value, masked) ? DesensitizedUtil.password(value) : masked;
    }

    private static String maskByType(String value, DesensitizationTypeEnum type) {
        switch (type) {
            case PASSWORD:
                return DesensitizedUtil.password(value);
            case MOBILE_PHONE:
                return DesensitizedUtil.mobilePhone(value);
            case EMAIL:
                return DesensitizedUtil.email(value);
            case ID_CARD:
                return DesensitizedUtil.idCardNum(value, 3, 2);
            case BANK_CARD:
                return DesensitizedUtil.bankCard(value);
            default:
                return value;
        }
    }
}
