# SpringMVC + RESTful API

## 项目结构

```
04-springmvc/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/bootcamp/
│       │       ├── aspect/          # AOP 切面
│       │       │   └── LoggingAspect.java
│       │       ├── common/          # 公共类
│       │       │   └── Result.java  # 统一返回体
│       │       ├── config/          # 配置类
│       │       │   ├── SpringConfig.java      # Spring 配置
│       │       │   ├── WebConfig.java         # SpringMVC 配置
│       │       │   └── WebAppInitializer.java # Web 初始化
│       │       ├── controller/      # Controller 层
│       │       │   ├── EmployeeController.java
│       │       │   └── HealthController.java
│       │       ├── entity/          # 实体类
│       │       │   └── Employee.java
│       │       ├── exception/       # 异常处理
│       │       │   ├── BusinessException.java
│       │       │   └── GlobalExceptionHandler.java
│       │       ├── interceptor/     # 拦截器
│       │       │   └── TokenInterceptor.java
│       │       ├── mapper/          # Mapper 接口
│       │       │   └── EmployeeMapper.java
│       │       └── service/         # Service 层
│       │           └── EmployeeService.java
│       └── resources/
│           ├── logback.xml          # 日志配置
│           └── mapper/              # Mapper XML 文件
│               └── EmployeeMapper.xml
├── sql/
│   └── init.sql                     # 数据库初始化脚本
└── pom.xml                          # Maven 配置
```

---

## 功能清单

### ✅ 1. SpringMVC 依赖
- `spring-webmvc` 5.3.30（Web MVC 框架）
- `jackson-databind` 2.15.2（JSON 序列化）
- `jackson-datatype-jsr310` 2.15.2（Java 8 日期时间支持）
- `javax.servlet-api` 4.0.1（Servlet API）

### ✅ 2. DispatcherServlet 配置
- 使用 `WebAppInitializer` 替代 web.xml
- 配置根容器（Spring）和 Servlet 容器（SpringMVC）
- 配置字符编码过滤器

### ✅ 3. RESTful API 接口
- `GET /employees` - 查询所有员工
- `GET /employees/{id}` - 查询单个员工
- `GET /employees/search` - 条件查询员工
- `POST /employees` - 新增员工
- `PUT /employees/{id}` - 更新员工
- `DELETE /employees/{id}` - 删除员工
- `POST /employees/batch` - 批量新增员工

### ✅ 4. 三种参数接收方式
- `@PathVariable` - URL 路径参数（如 `/employees/{id}`）
- `@RequestParam` - URL 查询参数（如 `?name=张三&department=研发部`）
- `@RequestBody` - 请求体 JSON 参数

### ✅ 5. 统一返回体 Result<T>
- 统一的返回格式：`{ code, message, data, timestamp }`
- 快捷方法：`Result.success()` 、`Result.error()`

### ✅ 6. 全局异常处理
- `@RestControllerAdvice` 统一拦截异常
- 处理业务异常、参数校验异常、空指针异常等
- 返回统一的错误格式

### ✅ 7. Token 拦截器
- 简易的 Token 验证
- 白名单机制（/、/health、/public/** 不需要验证）
- 拦截器执行流程：preHandle → Controller → postHandle → afterCompletion

### ✅ 8. 健康检查接口
- `GET /` - 欢迎页面
- `GET /health` - 健康检查
- `GET /public/token` - 获取 Token（模拟登录）

---

## 快速开始

### 1. 初始化数据库

```bash
mysql -u root -p < sql/init.sql
```

### 2. 修改数据库配置

编辑 `src/main/java/com/bootcamp/config/SpringConfig.java`：

```java
dataSource.setPassword("你的数据库密码");  // 第 34 行
```

### 3. 编译项目

```bash
cd /Users/chilly/go/src/github.com/chilly-java26/ssm-bootcamp/04-springmvc
mvn clean package
```

### 4. 启动项目

**方式 1：使用 Jetty 插件（推荐）**

```bash
mvn jetty:run
```

启动后访问：http://localhost:8080

**方式 2：部署到 Tomcat**

```bash
# 1. 打包
mvn clean package

# 2. 将 target/ssm-bootcamp-1.0.0.war 复制到 Tomcat 的 webapps 目录
cp target/ssm-bootcamp-1.0.0.war $TOMCAT_HOME/webapps/

# 3. 启动 Tomcat
$TOMCAT_HOME/bin/startup.sh

# 4. 访问
# http://localhost:8080/ssm-bootcamp-1.0.0/
```

---

## API 测试

### 1. 使用 curl 测试

**获取 Token：**

```bash
curl http://localhost:8080/public/token
```

**响应：**
```json
{
  "code": 200,
  "message": "获取 Token 成功",
  "data": {
    "token": "my-secret-token",
    "expiresIn": "7200",
    "tokenType": "Bearer"
  },
  "timestamp": 1672531200000
}
```

**查询所有员工：**

```bash
curl -H "Authorization: Bearer my-secret-token" \
     http://localhost:8080/employees
```

**根据 ID 查询员工：**

```bash
curl -H "Authorization: Bearer my-secret-token" \
     http://localhost:8080/employees/1
```

**条件查询员工：**

```bash
curl -H "Authorization: Bearer my-secret-token" \
     "http://localhost:8080/employees/search?department=研发部&minSalary=10000"
```

**新增员工：**

```bash
curl -X POST \
     -H "Authorization: Bearer my-secret-token" \
     -H "Content-Type: application/json" \
     -d '{"name":"钱七","department":"测试部","salary":11000}' \
     http://localhost:8080/employees
```

**更新员工：**

```bash
curl -X PUT \
     -H "Authorization: Bearer my-secret-token" \
     -H "Content-Type: application/json" \
     -d '{"name":"钱七","department":"测试部","salary":15000}' \
     http://localhost:8080/employees/5
```

**删除员工：**

```bash
curl -X DELETE \
     -H "Authorization: Bearer my-secret-token" \
     http://localhost:8080/employees/5
```

**批量新增员工：**

```bash
curl -X POST \
     -H "Authorization: Bearer my-secret-token" \
     -H "Content-Type: application/json" \
     -d '[
       {"name":"孙八","department":"财务部","salary":9000},
       {"name":"周九","department":"行政部","salary":8500}
     ]' \
     http://localhost:8080/employees/batch
```

### 2. 使用 Apifox 测试

**步骤：**

1. **导入项目**
   - 打开 Apifox
   - 新建项目：ssm-bootcamp
   - 设置 Base URL：http://localhost:8080

2. **配置环境变量**
   - 添加环境：dev
   - 添加变量：`token` = `my-secret-token`

3. **创建接口**

**a. 获取 Token**
```
GET /public/token
```

**b. 查询所有员工**
```
GET /employees
Headers:
  Authorization: Bearer {{token}}
```

**c. 新增员工**
```
POST /employees
Headers:
  Authorization: Bearer {{token}}
  Content-Type: application/json
Body:
{
  "name": "钱七",
  "department": "测试部",
  "salary": 11000
}
```

**d. 条件查询**
```
GET /employees/search?department=研发部&minSalary=10000
Headers:
  Authorization: Bearer {{token}}
```

4. **批量运行测试**
   - 创建测试集合
   - 添加断言（检查 code 是否为 200）
   - 运行自动化测试

---

## 核心知识点

### 1. SpringMVC 工作流程

```
1. 客户端发送请求 → DispatcherServlet（前端控制器）
2. DispatcherServlet → HandlerMapping（查找 Handler）
3. HandlerMapping 返回 HandlerExecutionChain（Handler + 拦截器）
4. DispatcherServlet → HandlerAdapter（调用 Handler）
5. HandlerAdapter → Controller（执行业务逻辑）
6. Controller 返回 ModelAndView 或 ResponseBody
7. DispatcherServlet → ViewResolver（解析视图，RESTful 可跳过）
8. 返回响应给客户端
```

### 2. @RestController vs @Controller

| 注解 | 作用 | 返回值 |
|------|------|--------|
| `@Controller` | 标识 Controller 类 | 返回视图名称（需要 ViewResolver） |
| `@RestController` | `@Controller + @ResponseBody` | 直接返回 JSON/XML（自动序列化） |

### 3. 三种参数接收方式

| 注解 | 适用场景 | 示例 |
|------|---------|------|
| `@PathVariable` | URL 路径参数 | `GET /employees/{id}` |
| `@RequestParam` | URL 查询参数 | `GET /employees?name=张三` |
| `@RequestBody` | 请求体 JSON | `POST /employees` + JSON Body |

### 4. 拦截器 vs 过滤器

| 特性 | 拦截器（Interceptor） | 过滤器（Filter） |
|------|---------------------|----------------|
| **规范** | Spring MVC | Servlet |
| **拦截范围** | 只拦截 Controller 请求 | 拦截所有请求（包括静态资源） |
| **执行时机** | DispatcherServlet 之后 | DispatcherServlet 之前 |
| **依赖注入** | 支持 | 不支持（需要手动获取 Bean） |
| **使用场景** | 登录验证、权限检查、日志记录 | 编码过滤、XSS 过滤 |

### 5. 统一返回体的好处

**优点：**
- 前端统一处理响应（只需判断 code）
- 便于监控和日志记录
- 便于错误追踪（通过 timestamp）

**示例：**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {...},
  "timestamp": 1672531200000
}
```

### 6. 全局异常处理的好处

**优点：**
- 统一异常处理逻辑
- 避免每个 Controller 都写 try-catch
- 返回统一的错误格式

**示例：**
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }
}
```

---

## RESTful API 设计规范

### 1. HTTP 方法语义

| 方法 | 语义 | 示例 |
|------|------|------|
| GET | 查询资源 | `GET /employees` |
| POST | 创建资源 | `POST /employees` |
| PUT | 更新资源（全量） | `PUT /employees/1` |
| PATCH | 更新资源（部分） | `PATCH /employees/1` |
| DELETE | 删除资源 | `DELETE /employees/1` |

### 2. URL 命名规范

| 规范 | 示例 |
|------|------|
| 使用复数名词 | `/employees` 而不是 `/employee` |
| 使用小写字母 | `/employees` 而不是 `/Employees` |
| 使用连字符 | `/employee-departments` 而不是 `/employee_departments` |
| 不使用动词 | `/employees` 而不是 `/getEmployees` |

### 3. 状态码规范

| 状态码 | 含义 | 使用场景 |
|-------|------|---------|
| 200 | OK | 成功 |
| 201 | Created | 创建成功 |
| 204 | No Content | 删除成功（无返回内容） |
| 400 | Bad Request | 参数错误 |
| 401 | Unauthorized | 未登录 |
| 403 | Forbidden | 无权限 |
| 404 | Not Found | 资源不存在 |
| 500 | Internal Server Error | 服务器错误 |

---

## 常见问题

### 1. 404 Not Found

**可能原因：**
- DispatcherServlet 的 URL 映射不正确
- Controller 的 @RequestMapping 路径不正确
- 没有启动项目

**解决：**
```bash
# 检查日志
tail -f logs/catalina.out  # Tomcat
tail -f target/jetty-logs/jetty.log  # Jetty

# 检查 URL 映射
# WebAppInitializer.getServletMappings() 应该返回 "/"
```

### 2. 405 Method Not Allowed

**原因：** HTTP 方法不匹配

**示例：**
```java
// Controller 定义了 POST
@PostMapping("/employees")
public Result<Employee> addEmployee(...) {...}

// 请求使用了 GET
curl http://localhost:8080/employees  # 错误！
```

**解决：** 使用正确的 HTTP 方法

```bash
curl -X POST http://localhost:8080/employees
```

### 3. 415 Unsupported Media Type

**原因：** 缺少 `Content-Type: application/json`

**解决：**
```bash
curl -X POST \
     -H "Content-Type: application/json" \  # 必须加这个
     -d '{"name":"张三"}' \
     http://localhost:8080/employees
```

### 4. Token 验证失败

**错误：** `{"code":401,"message":"Token 无效，请重新登录"}`

**解决：**
```bash
# 1. 获取 Token
curl http://localhost:8080/public/token

# 2. 使用 Token（注意格式：Bearer {token}）
curl -H "Authorization: Bearer my-secret-token" \
     http://localhost:8080/employees
```

### 5. JSON 序列化失败

**错误：** `HttpMessageNotWritableException`

**可能原因：**
- 实体类没有 getter 方法
- Jackson 版本不兼容

**解决：**
- 确保实体类有 getter/setter
- 检查 Jackson 依赖版本

---

## 下一步

继续迭代 5：Spring Boot 改造

