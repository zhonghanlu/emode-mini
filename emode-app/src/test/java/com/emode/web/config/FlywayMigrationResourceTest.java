package com.emode.web.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 增量迁移脚本打包测试
 */
class FlywayMigrationResourceTest {

    private static final String MIGRATION_LOCATION = "db/migration/V2__monitor_permissions_and_password_prompt.sql";

    @Test
    @DisplayName("V2 迁移脚本已打包：管理员取消初始密码标记并新增系统监控菜单与权限")
    void monitorMigrationShouldBePackaged() throws IOException {
        ClassPathResource resource = new ClassPathResource(MIGRATION_LOCATION);

        assertThat(resource.exists()).isTrue();
        String sql = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
        assertThat(sql)
                .contains("UPDATE `auth_user` SET `password_change_required` = 'no' WHERE `username` = 'admin'")
                .contains("'/system/monitor/index'", "'system:monitor:list'")
                .contains("'system:monitor:query'", "'system:monitor:kickout'");
    }
}
