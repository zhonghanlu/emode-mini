package com.emode.web.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Flyway 基线脚本打包测试：确保 sql/migration 被正确打入 classpath:db/migration
 */
class FlywayBaselineResourceTest {

    private static final String BASELINE_LOCATION = "db/migration/V1__baseline.sql";

    @Test
    @DisplayName("V1 基线脚本已打包到 classpath:db/migration 且包含核心表与种子数据")
    void baselineScriptShouldBePackagedWithCoreTables() throws IOException {
        ClassPathResource resource = new ClassPathResource(BASELINE_LOCATION);

        assertThat(resource.exists()).isTrue();
        String sql = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
        assertThat(sql).contains(
                "CREATE TABLE `auth_permission`",
                "CREATE TABLE `auth_role`",
                "CREATE TABLE `auth_role_permission`",
                "CREATE TABLE `auth_user`",
                "CREATE TABLE `auth_user_role`",
                "CREATE TABLE `sys_config`",
                "CREATE TABLE `sys_file`",
                "CREATE TABLE `sys_login_opt`",
                "CREATE TABLE `sys_notice`",
                "CREATE TABLE `sys_user_notice`",
                "CREATE TABLE `sys_user_opt`",
                "CREATE TABLE `ex_demo_item`");
        assertThat(sql)
                .contains("`password_change_required` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'no'")
                .contains("'admin'", "'manager', 'yes'")
                .contains("SET FOREIGN_KEY_CHECKS = 0;")
                .contains("SET FOREIGN_KEY_CHECKS = 1;");
    }
}
