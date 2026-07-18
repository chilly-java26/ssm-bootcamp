// Main.java
package com.example;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import java.math.BigDecimal;
import com.alibaba.druid.pool.DruidDataSource;

public class Main {
    public static void main(String[] args) {
        ApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class);
        EmployeeService service = ctx.getBean(EmployeeService.class);
        service.raiseSalary(1L, new BigDecimal("5000"));

        // 手动关闭 Druid 和 MySQL 驱动线程
        DruidDataSource ds = ctx.getBean(DruidDataSource.class);
        ds.close();
        com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
    }
}