# 04-springmvc 实现总结

## ✅ 实现清单

### 1. 引入 SpringMVC + Jackson 依赖
- `spring-webmvc` 5.3.30
- `jackson-databind` 2.15.2
- `jackson-datatype-jsr310` 2.15.2
- `javax.servlet-api` 4.0.1
- 打包方式改为 `war`

### 2. DispatcherServlet 配置
**文件：**`WebAppInitializer.java`

**功能：**
- 替代传统的 `web.xml` 配置
- 配置根容器（Spring）：`SpringConfig.class`
- 配置 Servlet 容器（SpringMVC）：`WebConfig.class`
- 配置字符编码过滤器：`CharacterEncodingFilter`
- URL 映射：`/` 拦截所有请求

### 3. SpringMVC 配置类
**文件：**`WebConfig.java`

**功能：**
- `@EnableWebMvc`：启用 SpringMVC
- 配置 Jackson JSON 序列化器
- 配置拦截器（Token 拦截器）
- 配置 CORS 跨域
- 配置静态资源处理

### 4. RESTful Controller
**文件：**`EmployeeController.java`

**接口列表：**
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/employees` | 查询所有员工 |
| GET | `/employees/{id}` | 查询单个员工 |
| GET | `/employees/search` | 条件查询 |
| POST | `/employees` | 新增员工 |
| PUT | `/employees/{id}` | 更新员工 |
| DELETE | `/employees/{id}` | 删除员工 |
| POST | `/employees/batch` | 批量新增 |

### 5. 三种参数接收方式
**a. @PathVariable（URL 路径参数）**
```java
@GetMapping("/{id}")
public Result<Employee> getEmployeeById(@PathVariable Long id) {
    // GET /employees/1
}
```

**b. @RequestParam（URL 查询参数）**
```java
@GetMapping("/search")
public Result<List<Employee>> searchEmployees(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String department) {
    // GET /employees/search?name=张三&department=研发部
}
```

**c. @RequestBody（请求体 JSON）**
```java
@PostMapping
public Result<Employee> addEmployee(@RequestBody Employee employee) {
    // POST /employees
    // Body: {"name":"张三","department":"研发部","salary":15000}
}
```

### 6. 统一返回体 Result<T>
**文件：**`Result.java`

**结构：**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {...},
  "timestamp": 1672531200000
}
```

**快捷方法：**
- `Result.success()` - 成功（无数据）
- `Result.success(data)` - 成功（有数据）
- `Result.error()` - 失败（默认消息）
- `Result.error(message)` - 失败（自定义消息）

### 7. 全局异常处理
**文件：**`GlobalExceptionHandler.java`

**功能：**
- `@RestControllerAdvice`：统一拦截异常
- 处理业务异常：`BusinessException`
- 处理参数校验异常：`IllegalArgumentException`
- 处理空指针异常：`NullPointerException`
- 处理所有未捕获异常：`Exception`

**示例：**
```java
@ExceptionHandler(BusinessException.class)
public Result<Void> handleBusinessException(BusinessException e) {
    return Result.error(e.getCode(), e.getMessage());
}
```

### 8. Token 拦截器
**文件：**`TokenInterceptor.java`

**功能：**
- 简易的 Token 验证
- 白名单机制：`/`、`/health`、`/public/**` 不需要验证
- 从请求头获取 Token：`Authorization: Bearer {token}`
- Token 无效返回 401

**拦截器流程：**
```
1. preHandle：Controller 执行前
2. Controller 方法执行
3. postHandle：Controller 执行后
4. afterCompletion：视图渲染后
```

### 9. 健康检查接口
**文件：**`HealthController.java`

**接口列表：**
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/` | 欢迎页面 |
| GET | `/health` | 健康检查 |
| GET | `/public/token` | 获取 Token |

---

## 项目结构

```
04-springmvc/
├── src/main/java/com/bootcamp/
│   ├── aspect/                   # AOP 切面
│   │   └── LoggingAspect.java
│   ├── common/                   # 公共类
│   │   └── Result.java
│   ├── config/                   # 配置类
│   │   ├── SpringConfig.java
│   │   ├── WebConfig.java
│   │   └── WebAppInitializer.java
│   ├── controller/               # Controller 层
│   │   ├── EmployeeController.java
│   │   └── HealthController.java
│   ├── entity/                   # 实体类
│   │   └── Employee.java
│   ├── exception/                # 异常处理
│   │   ├── BusinessException.java
│   │   └── GlobalExceptionHandler.java
│   ├── interceptor/              # 拦截器
│   │   └── TokenInterceptor.java
│   ├── mapper/                   # Mapper 接口
│   │   └── EmployeeMapper.java
│   └── service/                  # Service 层
│       └── EmployeeService.java
├── src/main/resources/
│   ├── logback.xml
│   └── mapper/
│       └── EmployeeMapper.xml
├── pom.xml
├── README.md
├── apifox-collection.json        # Apifox 测试集合
└── test-api.sh                   # API 测试脚本
```

---

## 核心知识点

### 1. SpringMVC 工作流程

```
客户端请求
  ↓
DispatcherServlet（前端控制器）
  ↓
HandlerMapping（查找 Handler）
  ↓
HandlerAdapter（调用 Handler）
  ↓
Controller（执行业务逻辑）
  ↓
返回 JSON（@RestController 自动序列化）
  ↓
客户端响应
```

### 2. @RestController vs @Controller

| 注解 | 作用 | 返回值 |
|------|------|--------|
| `@Controller` | 标识 Controller 类 | 返回视图名称 |
| `@RestController` | `@Controller + @ResponseBody` | 直接返回 JSON |

### 3. 拦截器 vs 过滤器

| 特性 | 拦截器 | 过滤器 |
|------|--------|--------|
| 规范 | Spring MVC | Servlet |
| 拦截范围 | Controller 请求 | 所有请求 |
| 执行时机 | DispatcherServlet 之后 | DispatcherServlet 之前 |
| 依赖注入 | 支持 | 不支持 |

### 4. RESTful API 设计规范

| HTTP 方法 | 语义 | 示例 |
|----------|------|------|
| GET | 查询 | `GET /employees` |
| POST | 创建 | `POST /employees` |
| PUT | 更新（全量） | `PUT /employees/1` |
| DELETE | 删除 | `DELETE /employees/1` |

**URL 命名规范：**
- 使用复数名词：`/employees` 而不是 `/employee`
- 使用小写字母：`/employees` 而不是 `/Employees`
- 不使用动词：`/employees` 而不是 `/getEmployees`

---

## 启动方式

### 方式 1：Jetty 插件（开发环境）

```bash
mvn jetty:run
```

### 方式 2：打包成 WAR 部署到 Tomcat

```bash
# 1. 打包
mvn clean package

# 2. 部署到 Tomcat
cp target/ssm-bootcamp-1.0.0.war $TOMCAT_HOME/webapps/

# 3. 启动 Tomcat
$TOMCAT_HOME/bin/startup.sh

# 4. 访问
# http://localhost:8080/ssm-bootcamp-1.0.0/
```

---

## API 测试

### 1. 使用 curl 测试

```bash
# 获取 Token
curl http://localhost:8080/public/token

# 查询所有员工
curl -H "Authorization: Bearer my-secret-token" \
     http://localhost:8080/employees

# 新增员工
curl -X POST \
     -H "Authorization: Bearer my-secret-token" \
     -H "Content-Type: application/json" \
     -d '{"name":"钱七","department":"测试部","salary":11000}' \
     http://localhost:8080/employees
```

### 2. 使用测试脚本

```bash
./test-api.sh
```

### 3. 使用 Apifox

导入 `apifox-collection.json` 文件到 Apifox 即可开始测试。

---

## 对比 03-spring 的变化

| 项目 | 03-spring | 04-springmvc |
|------|-----------|--------------|
| **打包方式** | jar | war |
| **运行方式** | main 方法 | Web 容器（Tomcat/Jetty） |
| **配置** | SpringConfig | SpringConfig + WebConfig |
| **Controller** | ❌ | ✅ EmployeeController |
| **统一返回** | ❌ | ✅ Result<T> |
| **全局异常** | ❌ | ✅ GlobalExceptionHandler |
| **拦截器** | ❌ | ✅ TokenInterceptor |
| **RESTful API** | ❌ | ✅ 完整的 CRUD 接口 |

---

## 迭代完成

✅ 所有需求均已实现：

1. ✅ 引入 spring-webmvc + Jackson 依赖
2. ✅ 配置 DispatcherServlet
3. ✅ 写 EmployeeController，返回 JSON
4. ✅ @RequestParam、@PathVariable、@RequestBody 各写一个接口
5. ✅ 封装统一返回体 Result<T>
6. ✅ @ControllerAdvice 全局异常处理
7. ✅ 加一个简易 Token 拦截器
8. ✅ Apifox 测试所有接口（提供了测试集合 JSON 文件）

**下一步：** 迭代 5 - Spring Boot 改造
