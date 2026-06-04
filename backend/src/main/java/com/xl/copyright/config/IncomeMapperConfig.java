package com.xl.copyright.config;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.mapper.MapperFactoryBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.xl.copyright.portal.mapper.IncomeMapper;

/**
 * IncomeMapper 配置类
 * 指定 IncomeMapper 使用 SelectDB 数据源的 SqlSessionFactory
 */
@Configuration
public class IncomeMapperConfig {

    @Bean
    public MapperFactoryBean<IncomeMapper> incomeMapper(
            @Qualifier("incomeSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        MapperFactoryBean<IncomeMapper> factoryBean = new MapperFactoryBean<>(IncomeMapper.class);
        factoryBean.setSqlSessionFactory(sqlSessionFactory);
        return factoryBean;
    }
}
