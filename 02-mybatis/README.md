# JDBC 原生体验

## 项目结构

### 步骤 1：创建数据库建表 SQL
- 文件：`scripts/init.sql`

### 步骤 2：创建 Maven 项目结构和 pom.xml
- 文件：`pom.xml`

### 步骤 3：创建 Employee 实体类（演示 PreparedStatement 查询）
- 文件：`JdbcDemo.java`

---

## 程序执行步骤

### 1. 初始化数据库

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source /Users/chilly/go/src/github.com/chilly-java26/ssm-bootcamp/01-jdbc/scripts/init.sql
```

### 2. 修改数据库连接配置

打开 `JdbcDemo.java`，根据你的实际情况修改：
- `USERNAME` - 你的 MySQL 用户名
- `PASSWORD` - 你的 MySQL 密码
- `URL` 中的端口和数据库名

### 3. 编译项目

```bash
cd /Users/chilly/go/src/github.com/chilly-java26/ssm-bootcamp/01-jdbc
mvn clean compile
```

### 4. 运行演示程序

```bash
mvn exec:java -Dexec.mainClass="com.bootcamp.jdbc.JdbcDemo"
```

---

## 演示效果

程序会依次展示：

### ✅ PreparedStatement 查询所有员工 - 安全的查询方式

```
========== 1. 使用 PreparedStatement 查询所有员工 ==========
数据库连接成功: com.mysql.cj.jdbc.ConnectionImpl@2a857f7b
资源已关闭
Employee{id=1, name='张三', department='研发部', salary=15000.00}
Employee{id=2, name='李四', department='市场部', salary=12000.00}
Employee{id=3, name='王五', department='研发部', salary=18000.00}
Employee{id=4, name='赵六', department='人力资源部', salary=10000.00}
```

### ✅ PreparedStatement 按部门查询 - 使用 ? 占位符，防 SQL 注入

```
========== 2. 使用 PreparedStatement 按部门查询（安全） ==========
Employee{id=1, name='张三', department='研发部', salary=15000.00}
Employee{id=3, name='王五', department='研发部', salary=18000.00}
```

### ⚠️ Statement 拼接字符串查询 - 正常情况下可以工作

```
========== 3. 使用 Statement 拼接字符串（正常查询） ==========
执行的 SQL: SELECT id, name, department, salary FROM employee WHERE department = '市场部'
Employee{id=2, name='李四', department='市场部', salary=12000.00}
```

### 🚨 SQL 注入演示 - 输入 `' OR '1'='1` 会返回所有数据

```
========== 4. SQL 注入演示（输入恶意参数） ==========
执行的 SQL: SELECT id, name, department, salary FROM employee WHERE department = '' OR '1'='1'
注入后返回的记录数: 4
Employee{id=1, name='张三', department='研发部', salary=15000.00}
Employee{id=2, name='李四', department='市场部', salary=12000.00}
Employee{id=3, name='王五', department='研发部', salary=18000.00}
Employee{id=4, name='赵六', department='人力资源部', salary=10000.00}
```

### ✅ PreparedStatement 防注入验证 - 相同输入返回 0 条记录

```
========== 5. 用 PreparedStatement 尝试相同输入（防注入） ==========
安全查询返回的记录数: 0
```

---

## JDBC 的三大痛点

**这就是为什么需要 MyBatis：**

1. **硬编码 SQL** - SQL 写在 Java 代码里，不便维护
2. **手动映射结果集** - 每个字段都要 `rs.getString()`、`rs.getLong()` 手动取
3. **手动关闭资源** - Connection、Statement、ResultSet 必须手动关闭，容易遗漏造成连接泄漏
