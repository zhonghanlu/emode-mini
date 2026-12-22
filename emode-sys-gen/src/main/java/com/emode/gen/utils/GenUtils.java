package com.emode.gen.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 代码生成工具类
 */
public final class GenUtils {

    private GenUtils() {
    }

    /**
     * 审计字段，实体继承 CommonEntity 后不再重复生成
     */
    private static final Set<String> AUDIT_COLUMNS = new HashSet<>(Arrays.asList(
            "del_flag", "create_by", "create_time", "update_by", "update_time"));

    public static boolean isAuditColumn(String columnName) {
        return AUDIT_COLUMNS.contains(columnName);
    }

    /**
     * 下划线/短横线转大驼峰
     */
    public static String toPascalCase(String str) {
        if (StringUtils.isBlank(str)) {
            return "";
        }
        String value = str.trim();
        if (value.indexOf('_') < 0 && value.indexOf('-') < 0 && value.indexOf(' ') < 0) {
            return Character.toUpperCase(value.charAt(0)) + value.substring(1);
        }
        StringBuilder result = new StringBuilder();
        for (String part : value.split("[_\\-\\s]+")) {
            if (part.isEmpty()) {
                continue;
            }
            result.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1).toLowerCase());
        }
        return result.toString();
    }

    /**
     * 转小驼峰
     */
    public static String toCamelCase(String str) {
        String pascal = toPascalCase(str);
        if (StringUtils.isEmpty(pascal)) {
            return "";
        }
        return Character.toLowerCase(pascal.charAt(0)) + pascal.substring(1);
    }

    /**
     * 转 kebab-case
     */
    public static String toKebabCase(String str) {
        if (StringUtils.isBlank(str)) {
            return "";
        }
        String value = str.trim().replace('_', '-');
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isUpperCase(c)) {
                if (i > 0 && value.charAt(i - 1) != '-') {
                    result.append('-');
                }
                result.append(Character.toLowerCase(c));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    /**
     * 去除注释中的特殊字符，避免破坏模板结构
     */
    public static String safeComment(String comment, String defaultText) {
        if (StringUtils.isBlank(comment)) {
            return StringUtils.isBlank(defaultText) ? "" : defaultText;
        }
        return comment.replace("\r", " ")
                .replace("\n", " ")
                .replace("*/", "* /")
                .replace("\"", "'")
                .trim();
    }

    /**
     * 数据库类型转 Java 类型
     */
    public static String resolveJavaType(String dataType, String columnType) {
        String type = StringUtils.defaultString(dataType).toLowerCase();
        String fullType = StringUtils.defaultString(columnType).toLowerCase();
        switch (type) {
            case "bigint":
                return "Long";
            case "int":
            case "integer":
            case "mediumint":
            case "smallint":
                return "Integer";
            case "tinyint":
                return fullType.startsWith("tinyint(1)") ? "Boolean" : "Integer";
            case "decimal":
            case "numeric":
                return "BigDecimal";
            case "double":
                return "Double";
            case "float":
                return "Float";
            case "bit":
            case "bool":
            case "boolean":
                return "Boolean";
            case "date":
                return "LocalDate";
            case "datetime":
            case "timestamp":
                return "LocalDateTime";
            case "time":
                return "LocalTime";
            case "blob":
            case "tinyblob":
            case "mediumblob":
            case "longblob":
            case "binary":
            case "varbinary":
                return "byte[]";
            default:
                return "String";
        }
    }

    /**
     * Java 类型对应的 import
     */
    public static String resolveJavaImport(String javaType) {
        switch (javaType) {
            case "BigDecimal":
                return "java.math.BigDecimal";
            case "LocalDate":
                return "java.time.LocalDate";
            case "LocalDateTime":
                return "java.time.LocalDateTime";
            case "LocalTime":
                return "java.time.LocalTime";
            default:
                return null;
        }
    }

    /**
     * Java 类型转前端 TS 类型
     */
    public static String resolveTsType(String javaType) {
        switch (javaType) {
            case "Long":
            case "Integer":
            case "BigDecimal":
            case "Double":
            case "Float":
                return "number";
            case "Boolean":
                return "boolean";
            default:
                return "string";
        }
    }
}
