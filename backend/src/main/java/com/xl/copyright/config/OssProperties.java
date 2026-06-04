package com.xl.copyright.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 阿里云 OSS 配置（与 hr-cms 共用 playlet.oss.* 前缀）
 */
@Lazy
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "playlet.oss")
public class OssProperties {

    private String endpoint;
    private String accessKey;
    private String accessSecret;
}
