package com.xl.copyright.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "ai-script-review")
public class AiScriptReviewProperties {

    private boolean enabled = true;

    private String apiKey;

    private String createUrl = "https://api.creatifyone.com/api/script_doctor/script_analysis";

    private String resultUrl = "https://api.creatifyone.com/api/script_doctor/result";

    private String src = "china";

    private String pricing = "paid";

    private String characterType = "live";

    private String pollCron = "0 0/30 * * * ?";

    private int timeoutMillis = 60000;
}
