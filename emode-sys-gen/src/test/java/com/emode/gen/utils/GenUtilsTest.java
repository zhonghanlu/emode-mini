package com.emode.gen.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 代码生成工具类测试
 */
class GenUtilsTest {

    @Test
    @DisplayName("空值与空白字符串返回空串")
    void shouldReturnEmptyWhenBlank() {
        assertThat(GenUtils.toPascalCase(null)).isEmpty();
        assertThat(GenUtils.toPascalCase("  ")).isEmpty();
        assertThat(GenUtils.toCamelCase("")).isEmpty();
        assertThat(GenUtils.toKebabCase(null)).isEmpty();
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "sys_user,SysUser",
            "user-name,UserName",
            "user name,UserName",
            "SYS_USER,SysUser",
            "user,User"
    })
    @DisplayName("下划线、短横线与空格转大驼峰")
    void shouldConvertToPascalCase(String source, String expected) {
        assertThat(GenUtils.toPascalCase(source)).isEqualTo(expected);
    }

    @Test
    @DisplayName("转小驼峰")
    void shouldConvertToCamelCase() {
        assertThat(GenUtils.toCamelCase("sys_user")).isEqualTo("sysUser");
        assertThat(GenUtils.toCamelCase("User")).isEqualTo("user");
    }

    @Test
    @DisplayName("转 kebab-case")
    void shouldConvertToKebabCase() {
        assertThat(GenUtils.toKebabCase("demoItem")).isEqualTo("demo-item");
        assertThat(GenUtils.toKebabCase("ex_demo_item")).isEqualTo("ex-demo-item");
    }

    @Test
    @DisplayName("清理注释中的特殊字符并处理默认值")
    void shouldMakeCommentSafe() {
        assertThat(GenUtils.safeComment("名称\n说明 */ \"x\"", "fallback"))
                .isEqualTo("名称 说明 * / 'x'");
        assertThat(GenUtils.safeComment("  ", "默认注释")).isEqualTo("默认注释");
        assertThat(GenUtils.safeComment(null, null)).isEmpty();
    }

    @ParameterizedTest(name = "{0}({1}) -> {2}")
    @CsvSource({
            "bigint,bigint,Long",
            "int,int,Integer",
            "integer,integer,Integer",
            "smallint,smallint,Integer",
            "tinyint,tinyint(1),Boolean",
            "tinyint,tinyint(4),Integer",
            "decimal,decimal,BigDecimal",
            "numeric,numeric,BigDecimal",
            "double,double,Double",
            "float,float,Float",
            "bit,bit,Boolean",
            "datetime,datetime,LocalDateTime",
            "timestamp,timestamp,LocalDateTime",
            "date,date,LocalDate",
            "time,time,LocalTime",
            "blob,blob,byte[]",
            "varchar,varchar(50),String"
    })
    @DisplayName("数据库类型映射为 Java 类型")
    void shouldResolveJavaType(String dataType, String columnType, String expected) {
        assertThat(GenUtils.resolveJavaType(dataType, columnType)).isEqualTo(expected);
    }

    @Test
    @DisplayName("未知或空数据库类型默认映射为 String")
    void shouldResolveUnknownTypeToString() {
        assertThat(GenUtils.resolveJavaType(null, null)).isEqualTo("String");
        assertThat(GenUtils.resolveJavaType("geometry", "geometry")).isEqualTo("String");
    }

    @Test
    @DisplayName("解析 Java 类型对应 import")
    void shouldResolveJavaImport() {
        assertThat(GenUtils.resolveJavaImport("BigDecimal")).isEqualTo("java.math.BigDecimal");
        assertThat(GenUtils.resolveJavaImport("LocalDate")).isEqualTo("java.time.LocalDate");
        assertThat(GenUtils.resolveJavaImport("LocalDateTime")).isEqualTo("java.time.LocalDateTime");
        assertThat(GenUtils.resolveJavaImport("LocalTime")).isEqualTo("java.time.LocalTime");
        assertThat(GenUtils.resolveJavaImport("String")).isNull();
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "Long,number",
            "Integer,number",
            "BigDecimal,number",
            "Double,number",
            "Float,number",
            "Boolean,boolean",
            "String,string",
            "LocalDateTime,string"
    })
    @DisplayName("Java 类型映射为前端 TS 类型")
    void shouldResolveTsType(String javaType, String expected) {
        assertThat(GenUtils.resolveTsType(javaType)).isEqualTo(expected);
    }

    @Test
    @DisplayName("识别审计字段与普通字段")
    void shouldIdentifyAuditColumn() {
        assertThat(GenUtils.isAuditColumn("del_flag")).isTrue();
        assertThat(GenUtils.isAuditColumn("create_time")).isTrue();
        assertThat(GenUtils.isAuditColumn("update_by")).isTrue();
        assertThat(GenUtils.isAuditColumn("sort")).isFalse();
    }
}
