package com.emode.web;


import com.emode.core.config.AopConfig;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author zhl
 * 启动程序
 */
@Slf4j
@Import(AopConfig.class)
@EnableAsync
@EnableScheduling
@MapperScan(value = {"com.emode.*.mapper", "com.emode.*.*.mapper"})
@EnableTransactionManagement
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class},
        scanBasePackages = {
                "com.emode.web.config",
                "com.emode.web.controller.*",
                "com.emode.web.runner",
                "com.emode.biz.*",
                "com.emode.common.*",
                "com.emode.core.*",
                "com.emode.sys.*",
                "com.emode.auth.*",
                "com.emode.base.*",
                "com.emode.file.*",
                "com.emode.gen.*",
                "com.emode.plugin.*",
                "com.emode.example.*",
                "com.emode.*.service.impl",
                "com.emode.*.mapperstruct",
                "com.emode.*.model.*",
                "com.emode.*.*.service.impl",
                "com.emode.*.*.mapperstruct",
                "com.emode.*.*.model.*"
        })
public class ModeApplication {

    public static void main(String[] args) {
        SpringApplication.run(ModeApplication.class, args);
    }

}
