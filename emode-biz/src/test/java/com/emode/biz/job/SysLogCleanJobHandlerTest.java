package com.emode.biz.job;

import com.emode.biz.base.SysLogCleanTask;
import com.xxl.job.core.context.XxlJobHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

/**
 * 过期日志清理 xxl-job 处理器测试
 */
@ExtendWith(MockitoExtension.class)
class SysLogCleanJobHandlerTest {

    @Mock
    private SysLogCleanTask sysLogCleanTask;

    private SysLogCleanJobHandler sysLogCleanJobHandler;

    @BeforeEach
    void setUp() {
        sysLogCleanJobHandler = new SysLogCleanJobHandler(sysLogCleanTask);
    }

    @Test
    @DisplayName("清理成功时写入执行日志且不标记失败")
    void shouldLogSuccessWhenCleanSuccess() {
        when(sysLogCleanTask.cleanExpiredLogs()).thenReturn("过期日志清理完成");

        try (MockedStatic<XxlJobHelper> xxlJobHelperMock = mockStatic(XxlJobHelper.class)) {
            sysLogCleanJobHandler.execute();

            xxlJobHelperMock.verify(() -> XxlJobHelper.log("过期日志清理完成"));
            xxlJobHelperMock.verify(() -> XxlJobHelper.handleFail(anyString()), never());
        }
    }

    @Test
    @DisplayName("清理异常时记录异常日志并标记任务失败")
    void shouldMarkFailWhenCleanThrowsException() {
        when(sysLogCleanTask.cleanExpiredLogs()).thenThrow(new IllegalStateException("数据库连接异常"));

        try (MockedStatic<XxlJobHelper> xxlJobHelperMock = mockStatic(XxlJobHelper.class)) {
            sysLogCleanJobHandler.execute();

            xxlJobHelperMock.verify(() -> XxlJobHelper.log(any(Throwable.class)));
            xxlJobHelperMock.verify(() -> XxlJobHelper.handleFail("数据库连接异常"));
        }
    }
}
