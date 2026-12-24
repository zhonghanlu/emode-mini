package com.emode.biz.job;

import com.emode.biz.base.SysLogCleanTask;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 过期日志清理 xxl-job 任务处理器，在 xxl-job-admin 中配置 JobHandler 为 sysLogCleanJobHandler
 *
 * @author zhl
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SysLogCleanJobHandler {

    private final SysLogCleanTask sysLogCleanTask;

    @XxlJob("sysLogCleanJobHandler")
    public void execute() {
        try {
            String result = sysLogCleanTask.cleanExpiredLogs();
            XxlJobHelper.log(result);
        } catch (Exception e) {
            log.error("过期日志清理任务执行失败：{}", e.getMessage(), e);
            XxlJobHelper.log(e);
            XxlJobHelper.handleFail(e.getMessage());
        }
    }
}
