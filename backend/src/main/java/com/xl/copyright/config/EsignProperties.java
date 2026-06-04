package com.xl.copyright.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * e签宝配置
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "esign")
public class EsignProperties {

    /** API 域名（沙箱：https://smlopenapi.esign.cn；正式：https://openapi.esign.cn） */
    private String host;

    /** 应用 AppID */
    private String appId;

    /** 应用 AppSecret */
    private String appSecret;


}
