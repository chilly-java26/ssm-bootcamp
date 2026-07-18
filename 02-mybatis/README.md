# MyBatis 替换 JDBC

## 项目结构

```
02-mybatis/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/bootcamp/
│   │   │       ├── entity/          # 实体类
│   │   │       │   └── Employee.java
│   │   │       ├── mapper/          # Mapper 接口
│   │   │       │   └── EmployeeMapper.java
│   │   │       ├── util/            # 工具类
│   │   │       │   └── MyBatisUtil.java
│   │   │       └── demo/            # 演示类
│   │   │           └── MyBatisDemo.java
│   │   └── resources/
│   │       ├── mybatis-config.xml   # MyBatis 配置文件
│   │       ├── logback.xml          # 日志配置
│   │       └── mapper/              # Mapper XML 文件
│   │           └── EmployeeMapper.xml
│   └── test/
│       └── java/
│           └── com/bootcamp/mapper/
│               └── EmployeeMapperTest.java  # JUnit 测试
├── sql/
│   └── init.sql                     # 数据库初始化脚本
└── pom.xml                          # Maven 配置
```

---

## 功能清单

### ✅ 1. 引入 MyBatis 依赖
- `mybatis` 3.5.13
- `pagehelper` 5.3.3（分页插件）
- `mybatis-generator-maven-plugin` 1.4.2（逆向工程）
- `junit` 4.13.2（单元测试）
- `logback-classic` 1.4.11（日志）

### ✅ 2. MyBatis Generator 逆向工程
- 根据数据库表自动生成：实体类、Mapper 接口、Mapper XML
- 配置文件：`generatorConfig.xml`
- 运行命令：`mvn mybatis-generator:generate` 或 `./run-generator.sh`
- 详细文档：[GENERATOR.md](GENERATOR.md)

### ✅ 3. MyBatis 配置文件
- `mybatis-config.xml`：数据源配置、别名、插件配置
- `EmployeeMapper.xml`：SQL 映射文件

### ✅ 4. CRUD 操作（使用 `#{}` 防注入）
- `insert`：新增员工，支持主键回填
- `deleteById`：根据 ID 删除
- `update`：更新员工信息
- `selectById`：根据 ID 查询
- `selectAll`：查询所有员工

### ✅ 4. 动态 SQL 条件查询
- 使用 `<where>` + `<if>` 标签实现动态条件
- 支持按姓名（模糊查询）、部门、薪资范围组合查询
- 自动去除多余的 `AND`

### ✅ 5. PageHelper 分页
- 配置 PageHelper 插件
- 使用 `PageHelper.startPage()` 实现分页
- 使用 `PageInfo` 获取分页信息（总记录数、总页数等）

### ✅ 6. JUnit 单元测试
- 测试所有 Mapper 方法
- 测试动态 SQL 各种条件组合
- 测试分页功能
- 测试分页 + 条件查询

---

## 快速开始

### 0. (可选) 使用 MyBatis Generator 生成代码

如果想体验逆向工程，可以先运行 Generator：

```bash
# 方式 1：使用脚本（推荐）
./run-generator.sh

# 方式 2：直接运行 Maven 命令
mvn mybatis-generator:generate
```

**注意：**
- 运行前需要修改 `generatorConfig.xml` 中的数据库密码
- 详细说明请查看：[GENERATOR.md](GENERATOR.md)

### 1. 初始化数据库

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source /Users/chilly/go/src/github.com/chilly-java26/ssm-bootcamp/02-mybatis/sql/init.sql
```

### 2. 修改数据库连接配置

编辑 `src/main/resources/mybatis-config.xml`，修改数据库连接信息：

```xml
<property name="username" value="你的用户名"/>
<property name="password" value="你的密码"/>
```

### 3. 编译项目

```bash
cd /Users/chilly/go/src/github.com/chilly-java26/ssm-bootcamp/02-mybatis
mvn clean compile
```

### 4. 运行演示程序

```bash
mvn exec:java -Dexec.mainClass="com.bootcamp.demo.MyBatisDemo"
```

### 5. 运行 JUnit 测试

```bash
# 运行所有测试
mvn test

# 运行单个测试类
mvn test -Dtest=EmployeeMapperTest

# 运行单个测试方法
mvn test -Dtest=EmployeeMapperTest#testInsert
```

---

## 演示效果

### 1. 基本 CRUD 操作

```
========== 1. 基本 CRUD 操作 ==========
新增员工数: 1
新增员工的自增主键 ID: 5
查询员工: Employee{id=5, name='钱七', department='测试部', salary=11000.00}
更新员工数: 1
所有员工数量: 5
Employee{id=1, name='张三', department='研发部', salary=15000.00}
Employee{id=2, name='李四', department='市场部', salary=12000.00}
Employee{id=3, name='王五', department='研发部', salary=18000.00}
Employee{id=4, name='赵六', department='人力资源部', salary=10000.00}
Employee{id=5, name='钱七', department='测试部', salary=13000.00}
删除员工数: 1
```

### 2. 动态 SQL 条件查询

```
========== 2. 动态 SQL 条件查询 ==========
--- 查询研发部员工 ---
Employee{id=1, name='张三', department='研发部', salary=15000.00}
Employee{id=3, name='王五', department='研发部', salary=18000.00}

--- 查询薪资 12000-18000 的员工 ---
Employee{id=1, name='张三', department='研发部', salary=15000.00}
Employee{id=2, name='李四', department='市场部', salary=12000.00}
Employee{id=3, name='王五', department='研发部', salary=18000.00}

--- 姓名包含'王'且薪资 >= 15000 ---
Employee{id=3, name='王五', department='研发部', salary=18000.00}
```

### 3. PageHelper 分页查询

```
========== 3. PageHelper 分页查询 ==========
--- 第 1 页，每页 2 条 ---
当前页: 1
每页显示: 2
总记录数: 4
总页数: 2
是否第一页: true
是否最后一页: false
Employee{id=1, name='张三', department='研发部', salary=15000.00}
Employee{id=2, name='李四', department='市场部', salary=12000.00}

--- 第 2 页，每页 2 条 ---
当前页: 2
是否第一页: false
是否最后一页: true
Employee{id=3, name='王五', department='研发部', salary=18000.00}
Employee{id=4, name='赵六', department='人力资源部', salary=10000.00}
```

---

## 核心知识点

### 1. `#{}` vs `${}`

| 占位符 | 说明 | 是否防注入 | 使用场景 |
|-------|------|----------|---------|
| `#{}` | 使用 `?` 预编译占位符 | ✅ 是 | **参数传值（推荐）** |
| `${}` | 直接字符串拼接 | ❌ 否 | 动态表名、列名（慎用） |

**示例：**
```xml
<!-- 安全：使用 #{} -->
SELECT * FROM employee WHERE name = #{name}
<!-- 实际执行：SELECT * FROM employee WHERE name = ? -->

<!-- 危险：使用 ${} -->
SELECT * FROM employee WHERE name = '${name}'
<!-- 实际执行：SELECT * FROM employee WHERE name = '张三' -->
<!-- 如果传入 ' OR '1'='1，会导致 SQL 注入 -->
```

### 2. 动态 SQL 标签

| 标签 | 作用 | 示例 |
|------|------|------|
| `<if>` | 条件判断 | `<if test="name != null">AND name = #{name}</if>` |
| `<where>` | 自动去除多余的 AND/OR | 包裹多个 `<if>` 标签 |
| `<choose>` | 类似 Java 的 switch | `<choose><when><otherwise>` |
| `<foreach>` | 循环（批量操作） | `IN (#{item})` |
| `<set>` | UPDATE 时自动去除多余逗号 | 用于动态更新字段 |

### 3. MyBatis 工作流程

```
1. 读取 mybatis-config.xml 配置文件
2. 构建 SqlSessionFactory（全局唯一）
3. 通过 SqlSessionFactory 获取 SqlSession
4. 通过 SqlSession.getMapper() 获取 Mapper 接口的代理对象
5. 调用 Mapper 方法，MyBatis 根据方法名找到 XML 中对应的 SQL
6. 执行 SQL，自动映射结果为 Java 对象
7. 提交事务（增删改需要手动 commit）
8. 关闭 SqlSession
```

### 4. PageHelper 使用注意事项

- `PageHelper.startPage()` **必须紧跟** Mapper 查询方法
- 分页只对第一个查询语句生效
- 查询后用 `PageInfo` 包装结果，获取分页信息

```java
// ✅ 正确
PageHelper.startPage(1, 10);
List<Employee> list = mapper.selectAll();
PageInfo<Employee> pageInfo = new PageInfo<>(list);

// ❌ 错误：中间有其他代码
PageHelper.startPage(1, 10);
System.out.println("准备查询");  // 分页失效！
List<Employee> list = mapper.selectAll();
```

---

## MyBatis 相比 JDBC 的优势

| 痛点 | JDBC | MyBatis |
|------|------|---------|
| **SQL 位置** | 硬编码在 Java 代码 | 写在 XML 文件，易维护 |
| **结果映射** | 手动 `rs.getString()` | 自动映射为 Java 对象 |
| **资源管理** | 手动 try-catch-finally 关闭 | 框架自动管理 |
| **参数传递** | 手动 `setString(1, value)` | 直接传对象或 `@Param` |
| **动态 SQL** | 手动拼接字符串 | `<if>` `<where>` 标签 |
| **分页查询** | 手写 LIMIT OFFSET | PageHelper 插件一行搞定 |

---

## 常见问题

### 1. 为什么增删改没有生效？

**原因**：忘记提交事务。

**解决**：
```java
mapper.insert(employee);
sqlSession.commit();  // 必须手动提交
```

或者在获取 SqlSession 时开启自动提交：
```java
SqlSession sqlSession = MyBatisUtil.getSqlSession(true);  // 自动提交
```

### 2. Mapper 方法找不到对应的 SQL

**错误信息**：`BindingException: Invalid bound statement`

**原因**：
- XML 文件路径不对
- XML 的 `namespace` 写错
- XML 的 `id` 和接口方法名不一致
- XML 文件没有在 `mybatis-config.xml` 中注册

### 3. PageHelper 分页不生效

**原因**：
- `PageHelper.startPage()` 和查询方法之间有其他代码
- PageHelper 插件没有在 `mybatis-config.xml` 中配置

---

## 下一步

继续迭代 3：Spring + MyBatis + 事务管理
