package com.emode.core.config;

import com.emode.core.aop.ApiMessageAdvisor;
import com.emode.core.aop.OptLogAspect;
import com.emode.core.aop.RateLimiterAspect;
import com.emode.core.aop.RepeatSubmitAspect;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhl
 * aop全局配置
 */
@Configuration
@ComponentScan("com.emode.core.aop")
public class AopConfig {

    @Bean
    public ApiMessageAdvisor createApiMessageAdvisorAspect() {
        return new ApiMessageAdvisor();
    }

    @Bean
    public RateLimiterAspect createRateLimiterAspect() {
        return new RateLimiterAspect();
    }

    @Bean
    public OptLogAspect optLogAspect(ApplicationEventPublisher eventPublisher) {
        return new OptLogAspect(eventPublisher);
    }

    @Bean
    public RepeatSubmitAspect repeatSubmitAspect() {
        return new RepeatSubmitAspect();
    }
}
