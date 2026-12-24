package com.emode.biz.base;

import com.emode.base.service.ISysLoginOptService;
import com.emode.base.service.ISysUserOptService;
import com.emode.core.config.properties.LogCleanProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 过期日志清理任务测试
 */
@ExtendWith(MockitoExtension.class)
class SysLogCleanTaskTest {

    @Mock
    private ISysLoginOptService sysLoginOptService;

    @Mock
    private ISysUserOptService sysUserOptService;

    private LogCleanProperties logCleanProperties;

    private SysLogCleanTask sysLogCleanTask;

    @BeforeEach
    void setUp() {
        logCleanProperties = new LogCleanProperties();
        sysLogCleanTask = new SysLogCleanTask(sysLoginOptService, sysUserOptService, logCleanProperties);
    }

    @Test
    @DisplayName("任务禁用时跳过清理且不删除数据")
    void shouldSkipWhenDisabled() {
        logCleanProperties.setEnabled(false);

        String result = sysLogCleanTask.cleanExpiredLogs();

        assertThat(result).contains("log-clean.enabled=false");
        verifyNoInteractions(sysLoginOptService, sysUserOptService);
    }

    @Test
    @DisplayName("保留天数非法时跳过清理且不删除数据")
    void shouldSkipWhenRetentionDaysInvalid() {
        logCleanProperties.setRetentionDays(0);

        String result = sysLogCleanTask.cleanExpiredLogs();

        assertThat(result).contains("log-clean.retention-days 必须大于 0");
        verifyNoInteractions(sysLoginOptService, sysUserOptService);
    }

    @Test
    @DisplayName("按保留天数删除过期登录日志与操作日志并返回摘要")
    void shouldCleanExpiredLogsAndReturnSummary() {
        logCleanProperties.setRetentionDays(30);
        when(sysLoginOptService.deleteBefore(any(LocalDateTime.class))).thenReturn(3);
        when(sysUserOptService.deleteBefore(any(LocalDateTime.class))).thenReturn(5);
        LocalDateTime before = LocalDateTime.now().minusDays(30);

        String result = sysLogCleanTask.cleanExpiredLogs();

        LocalDateTime after = LocalDateTime.now().minusDays(30);
        ArgumentCaptor<LocalDateTime> loginCutoffCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> optCutoffCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(sysLoginOptService).deleteBefore(loginCutoffCaptor.capture());
        verify(sysUserOptService).deleteBefore(optCutoffCaptor.capture());
        assertThat(loginCutoffCaptor.getValue()).isBetween(before, after);
        assertThat(optCutoffCaptor.getValue()).isEqualTo(loginCutoffCaptor.getValue());
        assertThat(result)
                .contains("保留天数：30")
                .contains("登录日志删除：3 条")
                .contains("操作日志删除：5 条");
    }
}
