原来：
spring-demo/
├── pom.xml
└── src/main/java/com/example/
    ├── Employee.java
    ├── EmployeeMapper.java
    ├── EmployeeService.java
    ├── AppConfig.java
    └── Main.java
└── src/main/resources/
    └── mapper/
        └── EmployeeMapper.xml

MVC改造后：
spring-mvc/
├── pom.xml                        ← 加 spring-webmvc + Jackson 依赖
├── src/main/java/com/example/
│   ├── Employee.java              ← 不变
│   ├── EmployeeMapper.java        ← 不变
│   ├── EmployeeMapper.xml         ← 不变
│   ├── EmployeeService.java       ← 不变
│   ├── LoggingAspect.java         ← 不变
│   ├── AppConfig.java             ← 父容器配置（Service、Mapper、事务）
│   ├── WebConfig.java             ← 新增：子容器配置（Controller）
│   ├── WebInitializer.java        ← 新增：替代 web.xml，启动 SpringMVC
│   ├── EmployeeController.java    ← 新增：RESTful 接口
│   └── Result.java                ← 新增：统一返回体

mvn clean jetty:run

项目构建步骤：
1. 定义Employee
2. 定义EmployeeMapper
3. 映射SQL和接口（EmployeeMapper.XML）
4. 编写Service：注释@Service，@Autowired mapper，@Transactional
5. 编写AppConfig：
注释：扫描mapper，扫描component，启用事务管理；
配置：data source，sql session factory，transaction manager。
6. 编写Main：从app context中取出service，直接调用service方法。
7. 添加LoggingAspect：环绕通知 加到 EmployeeService前后，Config开启EnableAspectJAutoProxy。

MVC改造步骤：
1. 父容器AppConfig指定去掉controller类的扫描
2. 添加WebConfig子容器，启用mvc、组件扫描controller包
3. 添加EmployeeController，实现Restful接口
4. 添加Result，Request对象
5. 添加WebInitializer，指定父子容器和入口路径

如何测试：
mvn clean compile jetty:run
curl -X PUT http://localhost:8080/employee/1/salary \
  -H "Content-Type: application/json" \
  -d '{"amount": 5000}'

父子容器关系是什么？
Controller 需要调 Service，所以子容器能访问父容器。
Service 不需要知道 Controller，所以父容器访问不到子容器。

父容器（AppConfig）：Service → Mapper → 数据源 → 事务管理器 → AOP
    ↑ 可以访问父容器的 Bean
子容器（WebConfig）：Controller → 调 Service
    ↑ 父容器不能访问子容器的 Bean