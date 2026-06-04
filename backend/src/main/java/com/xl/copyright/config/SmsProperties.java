package com.xl.copyright.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 阿里云短信配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "aliyun.sms")
public class SmsProperties {

    /** AccessKey ID */
    private String accessKeyId;

    /** AccessKey Secret */
    private String accessKeySecret;

    /** 短信签名 */
    private String signName;

    /** 登录验证码模板 CODE */
    private String loginTemplateCode;

    /** 注册验证码模板 CODE */
    private String registerTemplateCode;
}
