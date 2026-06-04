package com.xl.copyright;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.xl.copyright.**.mapper")
public class XlCopyrightApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(XlCopyrightApplication.class, args);
        String port = context.getEnvironment().getProperty("server.port", "8080");
        System.out.println();
        System.out.println("****************************************");
        System.out.println("**********  🎉 启 动 成 功 🎉  **********");
        System.out.println("**********  端 口：" + port + "  **********");
        System.out.println("****************************************");
        System.out.println();
    }
}
