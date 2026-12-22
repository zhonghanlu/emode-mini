package com.mini.common.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author zhl
 * @create 2024/7/17 10:57
 */
@Data
@Component
@ConfigurationProperties(prefix = "avatar-default")
public class AvatarDefaultProperties {

    private Long[] defaultAvatars;

}
