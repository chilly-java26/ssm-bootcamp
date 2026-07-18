package com.bootcamp.config;

import com.alibaba.druid.pool.DruidDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.mapper.MapperScannerConfigurer;
import org.springframework.context.annotation.*;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

/**
 * Spring 配置类
 * 使用 Java 配置替代 XML 配置
 */
@Configuration
@ComponentScan(basePackages = "com.bootcamp", 
               excludeFilters = @ComponentScan.Filter(
                   type = FilterType.ANNOTATION, 
                   classes = org.springframework.stereotype.Controller.class))  // 排除 Controller，由 WebConfig 扫描
@EnableAspectJAutoProxy  // 启用 AOP 自动代理
@EnableTransactionManagement  // 启用事务管理
public class SpringConfig {

    /**
     * 配置 Druid 数据源
     * @Bean 表示将方法返回值注册为 Spring Bean
     */
    @Bean
    public DataSource dataSource() {
        DruidDataSource dataSource = new DruidDataSource();
        
        // 基本配置
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        dataSource.setUrl("jdbc:mysql://localhost:3306/ssm_bootcamp?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true");
        dataSource.setUsername("root");
        dataSource.setPassword("root");
        
        // 连接池配置
        dataSource.setInitialSize(5);      // 初始连接数
        dataSource.setMinIdle(5);          // 最小空闲连接数
        dataSource.setMaxActive(20);       // 最大活跃连接数
        dataSource.setMaxWait(60000);      // 获取连接最大等待时间（毫秒）
        
        // 连接有效性检测
        dataSource.setTestWhileIdle(true);
        dataSource.setTestOnBorrow(false);
        dataSource.setTestOnReturn(false);
        dataSource.setValidationQuery("SELECT 1");
        dataSource.setTimeBetweenEvictionRunsMillis(60000);  // 检测间隔
        dataSource.setMinEvictableIdleTimeMillis(300000);    // 最小空闲时间
        
        return dataSource;
    }

    /**
     * 配置 MyBatis SqlSessionFactory
     * SqlSessionFactoryBean 是 MyBatis-Spring 提供的工厂类
     */
    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        
        // 设置数据源
        factoryBean.setDataSource(dataSource);
        
        // 设置 MyBatis 配置（别名、插件等）
        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration();
        configuration.setMapUnderscoreToCamelCase(true);  // 驼峰命名映射
        factoryBean.setConfiguration(configuration);
        
        // 设置 Mapper XML 文件位置
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        factoryBean.setMapperLocations(resolver.getResources("classpath:mapper/*.xml"));
        
        // 设置类型别名包（可选）
        factoryBean.setTypeAliasesPackage("com.bootcamp.entity");
        
        return factoryBean.getObject();
    }

    /**
     * 配置 Mapper 扫描器
     * 自动扫描指定包下的 Mapper 接口，生成代理对象
     * 
     * 注意：返回值必须是 MapperScannerConfigurer，不能是 BeanDefinitionRegistryPostProcessor
     */
    @Bean
    public MapperScannerConfigurer mapperScannerConfigurer() {
        MapperScannerConfigurer configurer = new MapperScannerConfigurer();
        configurer.setBasePackage("com.bootcamp.mapper");  // Mapper 接口所在包
        return configurer;
    }

    /**
     * 配置事务管理器
     * DataSourceTransactionManager 是 Spring JDBC 的事务管理器
     */
    @Bean
    public DataSourceTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
