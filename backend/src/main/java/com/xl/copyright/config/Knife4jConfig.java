package com.xl.copyright.config;

import org.springframework.context.annotation.Configuration;

/**
 * Knife4j API 文档配置
 * 访问地址：http://localhost:8080/api/doc.html
 *
 * knife4j-openapi2-spring-boot-starter 基于 springfox（Swagger2），
 * 文档信息通过 application.yml 中的 knife4j 配置项驱动，无需额外 Java 配置。
 * JWT 鉴权 Header 可在 doc.html 的【全局参数】中手动添加 Authorization。
 */
@Configuration
public class Knife4jConfig {
}
