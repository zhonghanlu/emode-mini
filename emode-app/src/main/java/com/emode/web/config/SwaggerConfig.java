package com.emode.web.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhl
 * 业务相关配置
 **/
@Slf4j
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                // 基本信息配置
                .info(new Info()
                        // 标题
                        .title("emode-framework Api")
                        // 描述Api接口文档的基本信息
                        .description("emode-framework 接口文档")
                        // 版本
                        .version("openApiV3")
                );
    }
}