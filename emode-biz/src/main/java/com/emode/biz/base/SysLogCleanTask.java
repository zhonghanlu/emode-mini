package com.emode.biz.base;

import com.emode.base.service.ISysLoginOptService;
import com.emode.base.service.ISysUserOptService;
import com.emode.core.config.properties.LogCleanProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 过期登录日志与操作日志清理任务。
 *
 * @author zhl
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SysLogCleanTask {

    private final ISysLoginOptService sysLoginOptService;

    private final ISysUserOptService sysUserOptService;

    private final LogCleanProperties logCleanProperties;

    /**
     * 按 log-clean.cron 定时清理超过保留天数的日志
     */
    @Scheduled(cron = "${log-clean.cron:0 30 3 * * ?}")
    public void cleanExpiredLogs() {
        if (!logCleanProperties.isEnabled()) {
            return;
        }
        int retentionDays = logCleanProperties.getRetentionDays();
        if (retentionDays <= 0) {
            log.warn("过期日志清理已跳过：log-clean.retention-days 必须大于 0，当前值：{}", retentionDays);
            return;
        }
        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays);
        try {
            int loginDeleted = sysLoginOptService.deleteBefore(cutoff);
            int optDeleted = sysUserOptService.deleteBefore(cutoff);
            log.info("过期日志清理完成，保留天数：{}，截止时间：{}，登录日志删除：{} 条，操作日志删除：{} 条",
                    retentionDays, cutoff, loginDeleted, optDeleted);
        } catch (Exception e) {
            log.error("过期日志清理失败：{}", e.getMessage(), e);
        }
    }
}
