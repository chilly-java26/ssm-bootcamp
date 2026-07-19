// AppConfig.java
package com.example.config;

import com.alibaba.druid.pool.DruidDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import javax.sql.DataSource;

@Configuration
// 父容器：不管理Controller
@ComponentScan({"com.example.service", "com.example.aspect"})
@MapperScan("com.example.mapper")      // 扫描 Mapper 接口
@EnableTransactionManagement           // 开启事务管理
@EnableAspectJAutoProxy                // 启用AOP自动代理
public class AppConfig {

    // 配置数据源
    @Bean
    public DataSource dataSource() {
        DruidDataSource ds = new DruidDataSource();
        ds.setDriverClassName("com.mysql.cj.jdbc.Driver");
        ds.setUrl("jdbc:mysql://localhost:3306/ssm_bootcamp");
        ds.setUsername("root");
        ds.setPassword("root");
        
        // 开启 Druid 监控统计功能
        try {
            ds.setFilters("stat,wall");  // stat: SQL监控, wall: 防火墙
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // 可选：慢SQL记录配置
        ds.setConnectionProperties("druid.stat.slowSqlMillis=1000;druid.stat.logSlowSql=true");
        
        return ds;
    }

    // 配置 SqlSessionFactory
    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource ds) throws Exception {
        SqlSessionFactoryBean factory = new SqlSessionFactoryBean();
        factory.setDataSource(ds);
        factory.setMapperLocations(
            new org.springframework.core.io.support.PathMatchingResourcePatternResolver()
                .getResources("classpath:mapper/*.xml")
        );
        return factory.getObject();
    }

    // 配置事务管理器
    @Bean
    public DataSourceTransactionManager txManager(DataSource ds) {
        return new DataSourceTransactionManager(ds);
    }
}