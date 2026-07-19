# Druid 监控页面配置修改说明

本文档说明了为在 `spring-mvc` 项目中开启 Druid 监控页面所做的配置修改。

---

## 背景

Druid 是阿里巴巴开源的数据库连接池，自带强大的监控功能。通过配置 Druid 的监控页面，可以实时查看：
- 数据源连接池状态
- SQL 执行统计（执行次数、耗时、慢 SQL）
- Web 应用请求统计
- SQL 防火墙拦截信息

但是，原项目中虽然使用了 Druid 作为数据源，但没有开启监控功能。本次修改的目标是：**在 Spring MVC 项目中启用 Druid 的 Web 监控页面**。

---

三个核心修改：
- pom.xml：降级到兼容版本（Spring 5.3.31、javax.servlet 3.1）
- AppConfig.java：开启 Druid 统计功能（setFilters("stat,wall")）
- WebInitializer.java：注册监控组件（StatViewServlet 和 WebStatFilter）

---

## 遇到的问题与解决方案

### 问题 1：Jakarta EE 和 javax.servlet 的兼容性问题

**问题描述：**
- 原项目使用 **Spring 6.x** 和 **Jakarta Servlet API 6.0**
- Druid 1.2.23 的 `StatViewServlet` 和 `WebStatFilter` 基于 **javax.servlet** API
- 两者不兼容，导致编译错误：`cannot access javax.servlet.http.HttpServlet`

**根本原因：**
- Java EE 8 之后，Oracle 将 Java EE 移交给 Eclipse 基金会
- Eclipse 将 Java EE 重命名为 **Jakarta EE**，包名从 `javax.*` 改为 `jakarta.*`
- Spring 6.x 使用 Jakarta EE 9+，而 Druid 还在使用旧的 javax 包

**解决方案：**
降级到兼容 javax.servlet 的版本：
- Spring 从 6.1.6 降级到 **5.3.31**（Spring 5.x 最后的稳定版）
- Servlet API 从 Jakarta 6.0 降级到 **javax.servlet-api 3.1.0**
- MyBatis-Spring 从 3.0.3 降级到 **2.1.1**
- Jetty 从 11.x 降级到 **9.4.51**

---

## 修改详情

### 修改 1：pom.xml - 调整依赖版本

**修改位置：** `/examples/spring-mvc/pom.xml`

#### 修改前：
```xml
<dependencies>
    <!-- Spring 6.x + Jakarta Servlet -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>6.1.6</version>
    </dependency>
    <!-- ... 其他 Spring 6.x 依赖 ... -->
    
    <dependency>
        <groupId>org.mybatis</groupId>
        <artifactId>mybatis-spring</artifactId>
        <version>3.0.3</version>
    </dependency>
    
    <dependency>
        <groupId>jakarta.servlet</groupId>
        <artifactId>jakarta.servlet-api</artifactId>
        <version>6.0.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.eclipse.jetty</groupId>
            <artifactId>jetty-maven-plugin</artifactId>
            <version>11.0.20</version>
        </plugin>
    </plugins>
</build>
```

#### 修改后：
```xml
<dependencies>
    <!-- Spring 降级到 5.3.31 -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>5.3.31</version>
    </dependency>
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-jdbc</artifactId>
        <version>5.3.31</version>
    </dependency>
    
    <!-- MyBatis 相关 -->
    <dependency>
        <groupId>org.mybatis</groupId>
        <artifactId>mybatis</artifactId>
        <version>3.5.13</version>
    </dependency>
    <dependency>
        <groupId>org.mybatis</groupId>
        <artifactId>mybatis-spring</artifactId>
        <version>2.1.1</version>  <!-- 降级到 2.x -->
    </dependency>

    <!-- 数据库驱动 + 连接池 -->
    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.33</version>
    </dependency>
    <dependency>
        <groupId>com.alibaba</groupId>
        <artifactId>druid</artifactId>
        <version>1.2.23</version>
    </dependency>

    <!-- AOP -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-aspects</artifactId>
        <version>5.3.31</version>
    </dependency>

    <!-- Spring MVC -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-webmvc</artifactId>
        <version>5.3.31</version>
    </dependency>

    <!-- JSON 序列化 -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
        <version>2.17.1</version>
    </dependency>

    <!-- Servlet API 改为 javax.servlet -->
    <dependency>
        <groupId>javax.servlet</groupId>
        <artifactId>javax.servlet-api</artifactId>
        <version>3.1.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.codehaus.mojo</groupId>
            <artifactId>exec-maven-plugin</artifactId>
            <version>3.1.0</version>
        </plugin>
        <plugin>
            <groupId>org.eclipse.jetty</groupId>
            <artifactId>jetty-maven-plugin</artifactId>
            <version>9.4.51.v20230217</version>  <!-- 降级到 9.x -->
        </plugin>
    </plugins>
</build>
```

#### 修改原因：
1. **Spring 5.3.31**：这是 Spring 5.x 系列的最后一个稳定版本，完全兼容 javax.servlet API
2. **mybatis-spring 2.1.1**：与 Spring 5.x 配套的版本
3. **javax.servlet-api 3.1.0**：Servlet 3.1 标准，与 Druid 兼容
4. **Jetty 9.4.51**：支持 Servlet 3.1 的 Jetty 版本

---

### 修改 2：AppConfig.java - 开启 Druid 监控统计

**修改位置：** `/examples/spring-mvc/src/main/java/com/example/config/AppConfig.java`

#### 修改前：
```java
@Bean
public DataSource dataSource() {
    DruidDataSource ds = new DruidDataSource();
    ds.setDriverClassName("com.mysql.cj.jdbc.Driver");
    ds.setUrl("jdbc:mysql://localhost:3306/ssm_bootcamp");
    ds.setUsername("root");
    ds.setPassword("root");
    return ds;  // 没有开启任何监控功能
}
```

#### 修改后：
```java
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
```

#### 修改原因：
1. **`setFilters("stat,wall")`**：
   - `stat`：开启 SQL 统计功能，记录每条 SQL 的执行次数、耗时等信息
   - `wall`：开启 SQL 防火墙，防止 SQL 注入攻击
   - 这是 Druid 监控的**核心配置**，不开启此项，监控页面将看不到 SQL 数据

2. **`setConnectionProperties(...)`**：
   - `druid.stat.slowSqlMillis=1000`：定义慢 SQL 阈值为 1000 毫秒（1 秒）
   - `druid.stat.logSlowSql=true`：开启慢 SQL 日志记录
   - 超过 1 秒的 SQL 会在监控页面被标红显示

---

### 修改 3：WebInitializer.java - 注册 Druid 监控组件

**修改位置：** `/examples/spring-mvc/src/main/java/com/example/config/WebInitializer.java`

#### 修改前：
```java
package com.example.config;

import jakarta.servlet.ServletContext;  // 使用 Jakarta API
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {
    
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class[]{AppConfig.class};
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class[]{WebConfig.class};
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }
    
    // 没有注册 Druid 的 Servlet 和 Filter
}
```

#### 修改后：
```java
package com.example.config;

import com.alibaba.druid.support.http.StatViewServlet;
import com.alibaba.druid.support.http.WebStatFilter;
import javax.servlet.FilterRegistration;  // 改为 javax.servlet
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRegistration;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class[]{AppConfig.class};
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class[]{WebConfig.class};
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }

    @Override
    public void onStartup(ServletContext servletContext) throws ServletException {
        super.onStartup(servletContext);
        
        // 注册 Druid 监控页面 Servlet
        ServletRegistration.Dynamic statViewServlet = 
            servletContext.addServlet("DruidStatView", new StatViewServlet());
        statViewServlet.addMapping("/druid/*");
        
        // 配置监控页面访问参数
        statViewServlet.setInitParameter("loginUsername", "admin");  // 登录用户名
        statViewServlet.setInitParameter("loginPassword", "admin");  // 登录密码
        statViewServlet.setInitParameter("resetEnable", "false");    // 禁用重置按钮
        // statViewServlet.setInitParameter("allow", "127.0.0.1");   // IP白名单（可选）
        
        // 注册 Druid Web 监控 Filter
        FilterRegistration.Dynamic webStatFilter = 
            servletContext.addFilter("DruidWebStatFilter", new WebStatFilter());
        webStatFilter.addMappingForUrlPatterns(null, false, "/*");
        
        // 配置 Filter 参数
        webStatFilter.setInitParameter("exclusions", "*.js,*.css,*.gif,*.jpg,*.png,*.ico,/druid/*");
        webStatFilter.setInitParameter("profileEnable", "true");  // 监控单个URL调用
    }
}
```

#### 修改原因：

**1. 注册 StatViewServlet（监控页面）**
```java
ServletRegistration.Dynamic statViewServlet = 
    servletContext.addServlet("DruidStatView", new StatViewServlet());
statViewServlet.addMapping("/druid/*");
```
- `StatViewServlet` 是 Druid 提供的监控页面 Servlet
- 映射到 `/druid/*` 路径，访问 `http://localhost:8090/druid/index.html` 即可打开监控页面
- 这是监控功能的**入口**

**2. 配置访问控制**
```java
statViewServlet.setInitParameter("loginUsername", "admin");
statViewServlet.setInitParameter("loginPassword", "admin");
statViewServlet.setInitParameter("resetEnable", "false");
```
- 设置登录用户名和密码，防止未授权访问
- `resetEnable=false` 禁用"重置"按钮，防止误操作清空监控数据
- 可选配置 IP 白名单 `allow` 参数，限制访问来源

**3. 注册 WebStatFilter（数据收集）**
```java
FilterRegistration.Dynamic webStatFilter = 
    servletContext.addFilter("DruidWebStatFilter", new WebStatFilter());
webStatFilter.addMappingForUrlPatterns(null, false, "/*");
```
- `WebStatFilter` 拦截所有 HTTP 请求，收集 Web 应用的统计信息
- 包括：URI 访问次数、响应时间、并发数等
- 这是监控数据的**采集器**

**4. 配置 Filter 排除规则**
```java
webStatFilter.setInitParameter("exclusions", "*.js,*.css,*.gif,*.jpg,*.png,*.ico,/druid/*");
webStatFilter.setInitParameter("profileEnable", "true");
```
- `exclusions`：排除静态资源和监控页面本身，避免无意义的统计
- `profileEnable=true`：开启单个 URL 调用的详细监控

---

## 修改总结

| 修改项 | 修改原因 | 影响 |
|-------|---------|-----|
| **pom.xml** | 解决 Jakarta 和 javax 的兼容性问题 | 需要降级 Spring、Servlet API、Jetty |
| **AppConfig.java** | 开启 Druid 的统计功能 | 不开启则监控页面无数据 |
| **WebInitializer.java** | 注册监控页面和数据采集组件 | 提供 Web 访问入口 |

---

## 使用方法

### 1. 启动应用
```bash
cd examples/spring-mvc
mvn jetty:run -Djetty.http.port=8090
```

### 2. 访问监控页面
- **URL:** http://localhost:8090/druid/index.html
- **用户名:** admin
- **密码:** admin

### 3. 触发数据库操作
执行一些 API 调用，生成监控数据：
```bash
# 查询员工
curl http://localhost:8090/employee/1

# 更新员工薪资
curl -X PUT http://localhost:8090/employee/1/salary \
  -H "Content-Type: application/json" \
  -d '{"amount": 1000}'
```

### 4. 查看监控数据
在监控页面可以看到：
- **数据源页面：** 连接池状态、活跃连接数
- **SQL 监控页面：** 执行的 SQL、执行次数、耗时统计
- **Web 应用页面：** API 请求次数、响应时间

---

## 注意事项

### 1. 版本兼容性
- 如果需要使用 Spring 6.x，需要等待 Druid 发布支持 Jakarta Servlet 的版本
- 或者自行实现 Servlet 适配器（较复杂，不推荐）

### 2. 生产环境安全
建议修改以下配置：
```java
// 修改默认密码
statViewServlet.setInitParameter("loginUsername", "your_username");
statViewServlet.setInitParameter("loginPassword", "strong_password");

// 配置 IP 白名单
statViewServlet.setInitParameter("allow", "127.0.0.1,192.168.1.0/24");

// 配置 IP 黑名单（可选）
statViewServlet.setInitParameter("deny", "192.168.1.100");
```

### 3. 监控数据保留
- Druid 监控数据保存在**内存**中
- 应用重启后数据会丢失
- 如需持久化，需要自行实现数据导出功能

---

## 参考资料

- [Druid 官方文档](https://github.com/alibaba/druid/wiki)
- [Druid 配置说明](https://github.com/alibaba/druid/wiki/%E9%85%8D%E7%BD%AE_StatViewServlet%E9%85%8D%E7%BD%AE)
- [Spring Framework 5.3.x 文档](https://docs.spring.io/spring-framework/docs/5.3.x/reference/html/)
