package com.emode.core.config;

import com.emode.common.enums.converter.RequestIntEnumConverterFactory;
import com.emode.common.enums.converter.RequestStringEnumConverterFactory;
import com.emode.core.config.properties.CorsProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.http.CacheControl;
import org.springframework.util.StringUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author zhl
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // swagger配置
        registry.addResourceHandler("/swagger-ui/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/springfox-swagger-ui/")
                .setCacheControl(CacheControl.maxAge(5, TimeUnit.HOURS).cachePublic());
        registry.addResourceHandler("/doc.html")
                .addResourceLocations("classpath:/META-INF/resources/")
                .setCacheControl(CacheControl.maxAge(5, TimeUnit.HOURS).cachePublic());
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/")
                .setCacheControl(CacheControl.maxAge(5, TimeUnit.HOURS).cachePublic());
    }

    /**
     * 跨域配置：仅允许配置的白名单来源跨域，未配置时保持同源访问
     */
    @Bean
    public CorsFilter corsFilter(CorsProperties corsProperties) {
        CorsConfiguration config = new CorsConfiguration();
        List<String> allowedOrigins = filterBlank(corsProperties.getAllowedOrigins());
        if (allowedOrigins.isEmpty()) {
            // 未配置跨域白名单时不放行任何跨域请求（同源请求不受影响）
            config.setAllowCredentials(false);
        } else {
            config.setAllowedOriginPatterns(allowedOrigins);
            config.setAllowedMethods(filterBlank(corsProperties.getAllowedMethods()));
            config.setAllowedHeaders(filterBlank(corsProperties.getAllowedHeaders()));
            config.setExposedHeaders(filterBlank(corsProperties.getExposedHeaders()));
            config.setAllowCredentials(corsProperties.isAllowCredentials());
            config.setMaxAge(corsProperties.getMaxAge());
        }
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }

    private List<String> filterBlank(List<String> values) {
        if (values == null) {
            return Collections.emptyList();
        }
        return values.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .collect(Collectors.toList());
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverterFactory(new RequestStringEnumConverterFactory());
        registry.addConverterFactory(new RequestIntEnumConverterFactory());
    }

}
