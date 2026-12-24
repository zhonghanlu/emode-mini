package com.emode.biz.base;

import com.emode.base.service.ISysLoginOptService;
import com.emode.base.service.ISysUserOptService;
import com.emode.core.config.properties.LogCleanProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
     * 清理超过保留天数的登录日志与操作日志
     *
     * @return 清理结果摘要
     */
    public String cleanExpiredLogs() {
        if (!logCleanProperties.isEnabled()) {
            log.info("过期日志清理已跳过：log-clean.enabled=false");
            return "过期日志清理已跳过：log-clean.enabled=false";
        }
        int retentionDays = logCleanProperties.getRetentionDays();
        if (retentionDays <= 0) {
            String message = "过期日志清理已跳过：log-clean.retention-days 必须大于 0，当前值：" + retentionDays;
            log.warn(message);
            return message;
        }
        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays);
        int loginDeleted = sysLoginOptService.deleteBefore(cutoff);
        int optDeleted = sysUserOptService.deleteBefore(cutoff);
        String message = String.format("过期日志清理完成，保留天数：%d，截止时间：%s，登录日志删除：%d 条，操作日志删除：%d 条",
                retentionDays, cutoff, loginDeleted, optDeleted);
        log.info(message);
        return message;
    }
}
