package com.mini.core.config;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.rolling.RollingFileAppender;

/**
 * @author zhl
 * @create 2025/8/26 13:56
 */
public class PaymentAppender extends RollingFileAppender<ILoggingEvent> {
    @Override
    protected void append(ILoggingEvent event) {
        if (event.getLevel().isGreaterOrEqual(Level.INFO)) {
            super.append(event); // 调用父类方法进行文件写入
        }
    }
}
