package com.example;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.Reader;

public class Main {
    public static void main(String[] args) throws Exception {
        // 读取 MyBatis 配置文件（数据库连接信息、Mapper 注册都在里面）
        Reader reader = Resources.getResourceAsReader("mybatis-config.xml");

        // 创建 SqlSessionFactory，配置解析、SQL缓存、生成会话
        SqlSessionFactory factory = new SqlSessionFactoryBuilder().build(reader);

        // try-with-resource 结束自动close
        try (SqlSession session = factory.openSession()) {
            EmployeeMapper mapper = session.getMapper(EmployeeMapper.class);
            Employee emp = mapper.selectById(1);
            System.out.println(emp.getName());
        }

        // 手动关闭 MySQL 驱动的后台线程，消除警告
        com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
    }
}