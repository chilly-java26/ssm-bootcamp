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