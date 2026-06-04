package com.xl.copyright.config;

import com.baomidou.mybatisplus.autoconfigure.SpringBootVFS;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.baomidou.mybatisplus.autoconfigure.MybatisPlusProperties;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

/**
 * 主库 MyBatis-Plus 配置。
 * 显式提供 sqlSessionFactory，避免被 SelectDB 的 SqlSessionFactory 误占默认装配。
 */
@Configuration
public class MainMybatisPlusConfig {

    @Primary
    @Bean(name = "sqlSessionFactory")
    public SqlSessionFactory sqlSessionFactory(
            @Qualifier("dataSource") DataSource dataSource,
            MybatisPlusProperties properties,
            ObjectProvider<Interceptor[]> interceptorsProvider,
            ObjectProvider<GlobalConfig> globalConfigProvider) throws Exception {
        MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
        factory.setDataSource(dataSource);
        factory.setVfs(SpringBootVFS.class);
        factory.setMapperLocations(properties.resolveMapperLocations());
        factory.setTypeAliasesPackage(properties.getTypeAliasesPackage());
        factory.setConfigurationProperties(properties.getConfigurationProperties());
        factory.setPlugins(interceptorsProvider.getIfAvailable());
        factory.setGlobalConfig(globalConfigProvider.getIfAvailable(properties::getGlobalConfig));
        if (properties.getConfiguration() != null) {
            MybatisConfiguration configuration = new MybatisConfiguration();
            properties.getConfiguration().applyTo(configuration);
            factory.setConfiguration(configuration);
        }
        return factory.getObject();
    }
}
