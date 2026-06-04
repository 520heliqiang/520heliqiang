package com.xl.copyright.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置
 * 注意：CORS 跨域由 SecurityConfig 中的 CorsConfigurationSource 统一处理
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    // 可在此添加拦截器、视图解析器、消息转换器等 MVC 配置
}
