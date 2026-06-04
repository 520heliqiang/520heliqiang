package com.xl.copyright.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "feishu.bot")
public class FeishuBotProperties {

    private String webhook;

    private String dramaCardTemplateId;

    private String scriptCardTemplateId;

    private int timeoutMillis = 5000;
}
