# Spring + MyBatis + 事务管理

## 项目结构

```
03-spring/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/bootcamp/
│   │   │       ├── config/          # Spring 配置
│   │   │       │   └── SpringConfig.java
│   │   │       ├── entity/          # 实体类
│   │   │       │   └── Employee.java
│   │   │       ├── mapper/          # Mapper 接口
│   │   │       │   └── EmployeeMapper.java
│   │   │       ├── service/         # 服务层（事务管理）
│   │   │       │   └── EmployeeService.java
│   │   │       ├── aspect/          # AOP 切面
│   │   │       │   └── LoggingAspect.java
│   │   │       └── demo/            # 演示类
│   │   │           └── SpringDemo.java
│   │   └── resources/
│   │       ├── mapper/              # Mapper XML 文件
│   │       │   └── EmployeeMapper.xml
│   │       └── logback.xml          # 日志配置
│   └── test/
│       └── java/
│           └── com/bootcamp/service/
│               └── EmployeeServiceTest.java  # JUnit 测试
├── sql/
│   └── init.sql                     # 数据库初始化脚本
└── pom.xml                          # Maven 配置
```

---

## 功能清单

### ✅ 1. Spring 依赖管理
- `spring-context` 5.3.30（IoC 容器）
- `spring-jdbc` 5.3.30（事务管理）
- `spring-aspects` 5.3.30（AOP 切面）
- `spring-test` 5.3.30（JUnit 测试支持）
- `druid` 1.2.20（阿里 Druid 连接池）
- `aspectjweaver` 1.9.19（AOP 织入）
- `mybatis-spring` 2.1.1（MyBatis-Spring 整合）

### ✅ 2. Java 配置（@Configuration + @Bean）
- **SpringConfig.java**：Spring 配置类
  - `@Configuration`：标识为配置类
  - `@ComponentScan`：扫描 @Service、@Component 等注解
  - `@EnableAspectJAutoProxy`：启用 AOP 自动代理
  - `@EnableTransactionManagement`：启用事务管理

- **Bean 管理**：
  - `dataSource()`：配置 Druid 数据源
  - `sqlSessionFactory()`：配置 MyBatis SqlSessionFactory
  - `mapperScannerConfigurer()`：自动扫描 Mapper 接口
  - `transactionManager()`：配置事务管理器

### ✅ 3. MyBatis 整合
- **SqlSessionFactoryBean**：MyBatis-Spring 提供的工厂类
  - 设置数据源
  - 设置 Mapper XML 文件位置
  - 设置类型别名包
  - 配置驼峰命名映射

- **MapperScannerConfigurer**：自动扫描 Mapper 接口
  - 扫描 `com.bootcamp.mapper` 包
  - 自动生成 Mapper 接口的代理对象
  - 注册到 Spring 容器

### ✅ 4. 事务管理（@Transactional）
- **EmployeeService**：服务层，使用 @Transactional 管理事务
  - 类级别 @Transactional：所有方法都启用事务
  - 方法级别 @Transactional(readOnly = true)：只读事务，优化性能
  - 事务回滚：抛出 RuntimeException 时自动回滚
  - 事务传播：默认 REQUIRED 传播行为

- **事务特性**：
  - 原子性（Atomicity）：要么全部成功，要么全部失败
  - 一致性（Consistency）：数据库从一个一致性状态转换到另一个一致性状态
  - 隔离性（Isolation）：多个事务并发执行时互不干扰
  - 持久性（Durability）：事务提交后，数据永久保存

### ✅ 5. AOP 日志切面
- **LoggingAspect**：记录 Service 方法执行耗时
  - `@Aspect`：标识为切面类
  - `@Pointcut`：定义切点（匹配 service 包下的所有方法）
  - `@Around`：环绕通知（在方法执行前后执行）
  - 记录方法名、执行耗时、异常信息

- **AOP 术语**：
  - **切面（Aspect）**：横切关注点的模块化（如日志、事务）
  - **连接点（JoinPoint）**：程序执行的某个点（如方法调用）
  - **切点（Pointcut）**：匹配连接点的表达式
  - **通知（Advice）**：在切点执行的动作（Before、After、Around 等）
  - **织入（Weaving）**：将切面应用到目标对象的过程

### ✅ 6. 自调用事务失效演示
- **问题**：在同一个类中，方法 A 调用方法 B，方法 B 的 @Transactional 会失效
- **原因**：Spring AOP 基于代理，自调用不会走代理对象，直接调用目标对象方法
- **解决方案**：
  1. 将被调用的方法提取到另一个 Service
  2. 通过 ApplicationContext 获取代理对象再调用
  3. 使用 @Autowired 注入自己（不推荐）

### ✅ 7. JUnit 集成测试
- **@RunWith(SpringJUnit4ClassRunner.class)**：使用 Spring 测试运行器
- **@ContextConfiguration**：指定 Spring 配置类
- **@Transactional**：测试方法自动回滚，不影响数据库
- **测试用例**：
  - 基本 CRUD 操作
  - 条件查询
  - 批量新增
  - 事务回滚验证
  - 只读事务
  - 自调用场景

---

## 快速开始

### 1. 初始化数据库

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source /Users/chilly/go/src/github.com/chilly-java26/ssm-bootcamp/03-spring/sql/init.sql
```

### 2. 修改数据库连接配置

编辑 `src/main/java/com/bootcamp/config/SpringConfig.java`，修改数据库连接信息：

```java
dataSource.setUrl("jdbc:mysql://localhost:3306/ssm_bootcamp?...");
dataSource.setUsername("你的用户名");
dataSource.setPassword("你的密码");
```

### 3. 编译项目

```bash
cd /Users/chilly/go/src/github.com/chilly-java26/ssm-bootcamp/03-spring
mvn clean compile
```

### 4. 运行演示程序

```bash
mvn exec:java
```

### 5. 运行 JUnit 测试

```bash
# 运行所有测试
mvn test

# 运行单个测试类
mvn test -Dtest=EmployeeServiceTest

# 运行单个测试方法
mvn test -Dtest=EmployeeServiceTest#testTransactionRollback
```

---

## 演示效果

### 1. 基本 CRUD 操作（带 AOP 日志）

```
========== 1. 基本 CRUD 操作 ==========

╔═══════════════════════════════════════╗
║ [AOP] 方法开始: EmployeeService.addEmployee()
╚═══════════════════════════════════════╝
新增员工: Employee{id=5, name='钱七', department='测试部', salary=11000}
╔═══════════════════════════════════════╗
║ [AOP] 方法结束: EmployeeService.addEmployee()
║ [AOP] 执行耗时: 45 ms
╚═══════════════════════════════════════╝
新增员工的自增主键 ID: 5
```

### 2. 事务回滚演示

```
========== 2. 事务管理测试 ==========

--- 测试事务回滚 ---
╔═══════════════════════════════════════╗
║ [AOP] 方法开始: EmployeeService.addEmployeeWithException()
╚═══════════════════════════════════════╝
新增员工: Employee{id=6, name='赵十', department='法务部', salary=12000}
╔═══════════════════════════════════════╗
║ [AOP] 方法异常: EmployeeService.addEmployeeWithException()
║ [AOP] 执行耗时: 12 ms
║ [AOP] 异常信息: 模拟业务异常，触发事务回滚
╚═══════════════════════════════════════╝
捕获异常: 模拟业务异常，触发事务回滚
事务已回滚，员工未插入数据库
验证：员工'赵十'是否存在？false
```

### 3. 自调用事务失效

```
========== 3. 自调用事务失效演示 ==========

=== 自调用测试 ===
外层方法没有 @Transactional
新增员工: Employee{id=7, name='自调用测试', department='研发部', salary=15000}

说明：
- selfInvokeTest() 方法内部调用 this.addEmployee()
- 这种自调用不会走 Spring 代理，事务和 AOP 都会失效
- 解决方案：
  1. 将被调用的方法提取到另一个 Service
  2. 通过 ApplicationContext 获取代理对象再调用
  3. 使用 @Autowired 注入自己（不推荐）
```

---

## 核心知识点

### 1. Spring IoC（控制反转）

| 概念 | 说明 |
|------|------|
| **IoC 容器** | Spring 容器负责创建对象、管理对象生命周期、注入依赖 |
| **Bean** | 由 Spring 容器管理的对象 |
| **依赖注入（DI）** | 通过 @Autowired 自动注入依赖对象 |
| **配置方式** | XML 配置、Java 配置（@Configuration + @Bean）、注解配置 |


**Java 配置示例：**
```java
@Configuration
@ComponentScan("com.bootcamp")
public class SpringConfig {
    @Bean
    public DataSource dataSource() {
        return new DruidDataSource();
    }
}
```

### 2. Spring AOP（面向切面编程）

| 术语 | 说明 | 示例 |
|------|------|------|
| **切面（Aspect）** | 横切关注点的模块化 | 日志、事务、权限 |
| **连接点（JoinPoint）** | 程序执行的某个点 | 方法调用、异常抛出 |
| **切点（Pointcut）** | 匹配连接点的表达式 | `execution(* com.bootcamp.service..*.*(..))` |
| **通知（Advice）** | 在切点执行的动作 | Before、After、Around、AfterReturning、AfterThrowing |
| **织入（Weaving）** | 将切面应用到目标对象 | 编译期、类加载期、运行期 |

**AOP 切面示例：**
```java
@Aspect
@Component
public class LoggingAspect {
    @Pointcut("execution(* com.bootcamp.service..*.*(..))")
    public void serviceLayer() {}
    
    @Around("serviceLayer()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long duration = System.currentTimeMillis() - start;
        System.out.println("执行耗时: " + duration + " ms");
        return result;
    }
}
```

### 3. Spring 事务管理

| 特性 | 说明 |
|------|------|
| **声明式事务** | 使用 @Transactional 注解，无需手动编写事务代码 |
| **编程式事务** | 使用 TransactionTemplate 手动控制事务 |
| **事务传播行为** | REQUIRED（默认）、REQUIRES_NEW、NESTED 等 |
| **事务隔离级别** | READ_UNCOMMITTED、READ_COMMITTED、REPEATABLE_READ、SERIALIZABLE |
| **只读事务** | @Transactional(readOnly = true)，优化查询性能 |
| **回滚规则** | 默认只回滚 RuntimeException 和 Error |

**@Transactional 常用属性：**
```java
@Transactional(
    propagation = Propagation.REQUIRED,  // 事务传播行为
    isolation = Isolation.DEFAULT,       // 事务隔离级别
    readOnly = false,                    // 是否只读
    timeout = 30,                        // 超时时间（秒）
    rollbackFor = Exception.class        // 回滚异常类型
)
```


### 4. Spring + MyBatis 整合

| 组件 | 作用 |
|------|------|
| **SqlSessionFactoryBean** | 创建 MyBatis SqlSessionFactory |
| **MapperScannerConfigurer** | 自动扫描 Mapper 接口，生成代理对象 |
| **DataSourceTransactionManager** | Spring JDBC 事务管理器 |
| **@MapperScan** | 简化 Mapper 扫描配置（可替代 MapperScannerConfigurer） |

**整合流程：**
```
1. 配置数据源（Druid）
2. 配置 SqlSessionFactory（指定数据源、Mapper 位置）
3. 配置 Mapper 扫描器（自动生成 Mapper 代理对象）
4. 配置事务管理器（关联数据源）
5. 开启事务管理（@EnableTransactionManagement）
```

### 5. Druid 连接池

| 配置项 | 说明 | 推荐值 |
|--------|------|--------|
| `initialSize` | 初始连接数 | 5 |
| `minIdle` | 最小空闲连接数 | 5 |
| `maxActive` | 最大活跃连接数 | 20 |
| `maxWait` | 获取连接最大等待时间（毫秒） | 60000 |
| `testWhileIdle` | 空闲时检测连接有效性 | true |
| `validationQuery` | 检测 SQL | SELECT 1 |
| `timeBetweenEvictionRunsMillis` | 检测间隔（毫秒） | 60000 |

**Druid 优势：**
- 高性能：性能优于 C3P0、DBCP
- 监控功能：提供 Web 监控界面
- 防 SQL 注入：内置 SQL 防火墙
- 连接泄漏监控：自动检测未关闭的连接

---

## 常见问题

### 1. 事务不生效？

**可能原因：**
- 方法没有被 Spring 代理（如 private 方法、自调用）
- 方法没有抛出 RuntimeException（checked 异常默认不回滚）
- 事务被手动 catch 了，没有重新抛出
- 数据库引擎不支持事务（如 MyISAM）

**解决方案：**
```java
// ✅ 正确：public 方法，抛出 RuntimeException
@Transactional
public void addEmployee(Employee employee) {
    mapper.insert(employee);
    if (error) {
        throw new RuntimeException("业务异常");
    }
}

// ❌ 错误：private 方法，Spring 无法代理
@Transactional
private void addEmployee(Employee employee) {
    mapper.insert(employee);
}
```


### 2. 自调用为什么事务失效？

**原因：**
Spring AOP 基于动态代理实现，自调用时 `this` 指向的是目标对象，而不是代理对象。

```java
@Service
public class EmployeeService {
    @Transactional
    public void methodA() {
        this.methodB();  // 自调用，不走代理
    }
    
    @Transactional
    public void methodB() {
        // 事务失效
    }
}
```

**解决方案：**
```java
// 方案 1：将 methodB 提取到另一个 Service
@Service
public class AnotherService {
    @Transactional
    public void methodB() {
        // 通过 Spring 代理调用，事务生效
    }
}

@Service
public class EmployeeService {
    @Autowired
    private AnotherService anotherService;
    
    @Transactional
    public void methodA() {
        anotherService.methodB();  // 通过代理对象调用
    }
}
```

### 3. AOP 切面不生效？

**可能原因：**
- 忘记添加 @EnableAspectJAutoProxy
- 忘记添加 @Component 注解
- 切点表达式写错
- 缺少 aspectjweaver 依赖

**验证：**
```bash
# 检查是否有 AOP 日志输出
mvn exec:java
```

### 4. Mapper 找不到？

**错误信息：**
```
org.springframework.beans.factory.NoSuchBeanDefinitionException: 
No qualifying bean of type 'com.bootcamp.mapper.EmployeeMapper'
```

**原因：**
- MapperScannerConfigurer 的 basePackage 配置错误
- Mapper 接口不在扫描包下
- Mapper XML 文件路径不对

**解决：**
```java
@Bean
public MapperScannerConfigurer mapperScannerConfigurer() {
    MapperScannerConfigurer configurer = new MapperScannerConfigurer();
    configurer.setBasePackage("com.bootcamp.mapper");  // 确保包名正确
    return configurer;
}
```

---

## 对比：JDBC → MyBatis → Spring + MyBatis

| 方面 | JDBC | MyBatis | Spring + MyBatis |
|------|------|---------|------------------|
| **数据源管理** | 手动创建连接 | 配置文件管理 | Spring 统一管理（@Bean） |
| **SQL 位置** | Java 代码中 | XML 文件 | XML 文件 |
| **结果映射** | 手动 rs.getString() | 自动映射 | 自动映射 |
| **事务管理** | 手动 commit/rollback | 手动 commit/rollback | @Transactional 声明式事务 |
| **资源管理** | 手动 close | MyBatisUtil 工具类 | Spring 自动管理 |
| **依赖注入** | 无 | 无 | @Autowired 自动注入 |
| **AOP 支持** | 无 | 无 | 支持（日志、权限、监控） |
| **测试支持** | 手动测试 | JUnit | Spring Test（自动回滚） |

---

## 下一步

继续迭代 4：Spring MVC + RESTful API
