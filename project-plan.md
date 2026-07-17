# 项目计划

## 迭代 1：JDBC 原生体验（30 分钟）
1. 建库建表 employee（id, name, department, salary）（1.2，掌握）
2. 搭建 Maven 项目，引入 mysql-connector-java（1.5，掌握）
3. 用 DriverManager 获取连接，PreparedStatement 完成一次查询（1.3，掌握）
4. 故意用 Statement 拼接字符串演示 SQL 注入（1.4，掌握）
5. 感受手动关闭资源和硬编码 SQL 的痛苦——这就是引入 MyBatis 的原因

## 迭代 2：MyBatis 替换 JDBC（1.5 小时）
1. 引入 mybatis 依赖，沿用上面的 employee 表（1.5，掌握）
2. 写 mybatis-config.xml + EmployeeMapper 接口 + XML（2.1，掌握）
3. 用 `#{}` 实现增删改查（2.2，掌握）
4. 加一个条件查询（动态 SQL：`<if>` + `<where>`）（2.3，掌握）
5. 加 PageHelper 分页（2.4，掌握）
6. JUnit 测试所有 Mapper 方法（6.3，掌握）

## 迭代 3：Spring + MyBatis + 事务（2 小时）
1. 引入 spring-context、spring-jdbc、Druid 依赖（1.5，掌握）
2. 用 @Configuration + @Bean 管理数据源和事务（3.1，掌握）
3. SqlSessionFactoryBean + MapperScannerConfigurer 整合 MyBatis（3.2，掌握）
4. 新建 EmployeeService，加 @Transactional（3.3，掌握）
5. 写 AOP 日志切面，记录 Service 方法耗时（3.4，掌握）
6. 故意制造自调用场景，观察事务失效（3.3 反面实践，掌握）
7. JUnit 测试事务回滚（6.3，掌握）

## 迭代 4：SpringMVC RESTful 接口（2 小时）
1. 引入 spring-webmvc + Jackson 依赖（1.5，掌握）
2. 配置 DispatcherServlet（5.2，掌握）
3. 写 EmployeeController，返回 JSON（4.1，掌握）
4. @RequestParam、@PathVariable、@RequestBody 各写一个接口（4.2，掌握）
5. 封装统一返回体 `Result<T>`（4.3，掌握）
6. @ControllerAdvice 全局异常处理（4.4，掌握）
7. 加一个简易 Token 拦截器（4.5，掌握）
8. Apifox 测试所有接口

## 迭代 5：SSM 整合 + 企业级收尾（2 小时）
1. 区分父子容器扫描包（父扫 Service/Mapper，子扫 Controller）（5.1，掌握）
2. 整合 web.xml / WebApplicationInitializer（5.2，掌握）
3. 从 Controller → Service → Mapper 全链路跑通
4. 故意让子容器也扫 Service，观察事务失效并修复（5.1 反面实践，掌握）
5. 加入 JWT 登录接口，拦截器改为 JWT 校验（6.1，掌握）
6. 配置 Logback 打印 SQL（6.2，掌握）
7. 配置 Druid 监控页面（6.2，掌握）
8. 用 JUnit + Spring Test 测试 Service，MockMvc 测试 Controller（6.3，掌握）