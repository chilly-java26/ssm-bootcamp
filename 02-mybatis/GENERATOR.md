# MyBatis Generator 逆向工程使用指南

## 什么是 MyBatis Generator？

MyBatis Generator（MBG）是 MyBatis 官方提供的代码生成工具，可以根据数据库表结构自动生成：
1. **实体类（Entity）**：与数据库表对应的 Java Bean
2. **Mapper 接口**：定义数据库操作方法
3. **Mapper XML 文件**：SQL 映射文件

---

## 快速开始

### 1. 修改数据库配置

编辑 `src/main/resources/generatorConfig.xml`，修改数据库连接信息：

```xml
<jdbcConnection 
    driverClass="com.mysql.cj.jdbc.Driver"
    connectionURL="jdbc:mysql://localhost:3306/ssm_bootcamp?..."
    userId="root"
    password="你的密码">  <!-- 修改这里 -->
</jdbcConnection>
```

### 2. 确保数据库表已创建

```bash
mysql -u root -p
USE ssm_bootcamp;
SHOW TABLES;  # 确认 employee 表存在
```

### 3. 运行 MyBatis Generator

```bash
cd /Users/chilly/go/src/github.com/chilly-java26/ssm-bootcamp/02-mybatis
mvn mybatis-generator:generate
```

### 4. 查看生成的代码

生成后会自动创建以下文件：

```
src/main/java/com/bootcamp/entity/Employee.java          # 实体类
src/main/java/com/bootcamp/mapper/EmployeeMapper.java    # Mapper 接口
src/main/resources/mapper/EmployeeMapper.xml             # Mapper XML
```

---

## 生成的方法说明

MyBatis Generator 默认生成以下方法：

### 1. 插入方法

| 方法名 | 说明 | 示例 |
|-------|------|------|
| `insert(Employee record)` | 插入所有字段（包括 null） | `mapper.insert(employee)` |
| `insertSelective(Employee record)` | **只插入非 null 字段（推荐）** | `mapper.insertSelective(employee)` |

**区别示例：**
```java
Employee emp = new Employee();
emp.setName("张三");
// department 和 salary 为 null

// insert：INSERT INTO employee (id, name, department, salary) VALUES (?, ?, NULL, NULL)
mapper.insert(emp);

// insertSelective：INSERT INTO employee (name) VALUES (?)  ← 只插入非 null 字段
mapper.insertSelective(emp);
```

### 2. 查询方法

| 方法名 | 说明 | 示例 |
|-------|------|------|
| `selectByPrimaryKey(Long id)` | 根据主键查询 | `mapper.selectByPrimaryKey(1L)` |

### 3. 更新方法

| 方法名 | 说明 | 示例 |
|-------|------|------|
| `updateByPrimaryKey(Employee record)` | 更新所有字段（包括 null） | `mapper.updateByPrimaryKey(employee)` |
| `updateByPrimaryKeySelective(Employee record)` | **只更新非 null 字段（推荐）** | `mapper.updateByPrimaryKeySelective(employee)` |

**区别示例：**
```java
Employee emp = new Employee();
emp.setId(1L);
emp.setSalary(new BigDecimal("20000"));
// name 和 department 为 null

// updateByPrimaryKey：UPDATE employee SET name=NULL, department=NULL, salary=20000 WHERE id=1
mapper.updateByPrimaryKey(emp);  // ← 会把 name 和 department 更新为 NULL！

// updateByPrimaryKeySelective：UPDATE employee SET salary=20000 WHERE id=1  ← 只更新 salary
mapper.updateByPrimaryKeySelective(emp);  // ← 推荐！
```

### 4. 删除方法

| 方法名 | 说明 | 示例 |
|-------|------|------|
| `deleteByPrimaryKey(Long id)` | 根据主键删除 | `mapper.deleteByPrimaryKey(1L)` |

---

## 配置说明

### 1. 生成策略配置

在 `generatorConfig.xml` 中可以控制生成哪些方法：

```xml
<table 
    tableName="employee" 
    domainObjectName="Employee"
    enableCountByExample="false"      <!-- 不生成 countByExample -->
    enableUpdateByExample="false"     <!-- 不生成 updateByExample -->
    enableDeleteByExample="false"     <!-- 不生成 deleteByExample -->
    enableSelectByExample="false"     <!-- 不生成 selectByExample -->
    selectByExampleQueryId="false">   <!-- 不生成 selectByExampleWithBLOBs -->
</table>
```

**建议**：Example 方法会生成大量复杂的代码，一般项目用不上，建议都设为 `false`。

### 2. 实体类配置

```xml
<javaModelGenerator 
    targetPackage="com.bootcamp.entity"  <!-- 实体类包名 -->
    targetProject="src/main/java">       <!-- 生成目录 -->
    <property name="enableSubPackages" value="false"/>  <!-- 不使用子包 -->
    <property name="trimStrings" value="true"/>         <!-- 去除字符串前后空格 -->
</javaModelGenerator>
```

### 3. Mapper 接口配置

```xml
<javaClientGenerator 
    type="XMLMAPPER"                     <!-- 生成 XML 方式的 Mapper -->
    targetPackage="com.bootcamp.mapper" 
    targetProject="src/main/java">
</javaClientGenerator>
```

**type 选项：**
- `XMLMAPPER`：生成基于 XML 的 Mapper（推荐）
- `ANNOTATEDMAPPER`：生成基于注解的 Mapper

### 4. 生成多个表

如果需要为多个表生成代码，在 `generatorConfig.xml` 中添加多个 `<table>` 标签：

```xml
<table tableName="employee" domainObjectName="Employee" .../>
<table tableName="department" domainObjectName="Department" .../>
<table tableName="project" domainObjectName="Project" .../>
```

---

## 注意事项

### 1. 代码覆盖问题

⚠️ **重要**：MyBatis Generator 会覆盖已存在的文件！

- **实体类和 Mapper 接口**：直接覆盖
- **Mapper XML 文件**：追加内容（不会覆盖，但会重复）

**建议：**
- 首次生成后，手动修改的代码不要再次运行生成器
- 如果需要重新生成，先备份手动修改的代码
- 或者将手动编写的方法放到单独的文件中

### 2. 生成的代码只包含基础 CRUD

Generator 生成的是基础的 CRUD 方法，复杂的业务查询需要手动编写：

**生成的方法：**
- `insert` / `insertSelective`
- `selectByPrimaryKey`
- `updateByPrimaryKey` / `updateByPrimaryKeySelective`
- `deleteByPrimaryKey`

**需要手动编写的方法：**
- 条件查询（按姓名、部门、薪资范围等）
- 分页查询
- 批量操作
- 统计查询
- 连表查询

### 3. 数据库连接问题

如果运行时报错 `Access denied` 或 `Communications link failure`，检查：

1. 数据库密码是否正确
2. 数据库是否启动
3. 表是否存在

```bash
# 测试数据库连接
mysql -u root -p -e "USE ssm_bootcamp; SHOW TABLES;"
```

---

## 完整示例

### 1. 运行 Generator

```bash
mvn mybatis-generator:generate
```

**输出：**
```
[INFO] Connecting to the Database
[INFO] Introspecting table employee
[INFO] Generating Record class for table employee
[INFO] Generating Mapper Interface for table employee
[INFO] Generating SQL Map for table employee
[INFO] Saving file EmployeeMapper.xml
[INFO] Saving file Employee.java
[INFO] Saving file EmployeeMapper.java
```

### 2. 生成的实体类

`src/main/java/com/bootcamp/entity/Employee.java`：

```java
public class Employee {
    private Long id;
    private String name;
    private String department;
    private BigDecimal salary;

    // getter/setter 方法
}
```

### 3. 生成的 Mapper 接口

`src/main/java/com/bootcamp/mapper/EmployeeMapper.java`：

```java
public interface EmployeeMapper {
    int deleteByPrimaryKey(Long id);
    int insert(Employee record);
    int insertSelective(Employee record);
    Employee selectByPrimaryKey(Long id);
    int updateByPrimaryKeySelective(Employee record);
    int updateByPrimaryKey(Employee record);
}
```

### 4. 生成的 Mapper XML

`src/main/resources/mapper/EmployeeMapper.xml`：

```xml
<mapper namespace="com.bootcamp.mapper.EmployeeMapper">
  <resultMap id="BaseResultMap" type="com.bootcamp.entity.Employee">
    <id column="id" property="id" />
    <result column="name" property="name" />
    <result column="department" property="department" />
    <result column="salary" property="salary" />
  </resultMap>
  
  <sql id="Base_Column_List">
    id, name, department, salary
  </sql>
  
  <select id="selectByPrimaryKey" resultMap="BaseResultMap">
    SELECT <include refid="Base_Column_List" />
    FROM employee
    WHERE id = #{id}
  </select>
  
  <!-- 其他方法的 SQL... -->
</mapper>
```

### 5. 使用生成的代码

```java
// 获取 Mapper
EmployeeMapper mapper = sqlSession.getMapper(EmployeeMapper.class);

// 插入（只插入非 null 字段）
Employee employee = new Employee();
employee.setName("张三");
employee.setDepartment("研发部");
employee.setSalary(new BigDecimal("15000"));
mapper.insertSelective(employee);

// 查询
Employee emp = mapper.selectByPrimaryKey(1L);

// 更新（只更新非 null 字段）
Employee update = new Employee();
update.setId(1L);
update.setSalary(new BigDecimal("20000"));  // 只更新薪资
mapper.updateByPrimaryKeySelective(update);

// 删除
mapper.deleteByPrimaryKey(1L);

// 提交事务
sqlSession.commit();
```

---

## MyBatis Generator vs 手动编写

| 方面 | Generator 生成 | 手动编写 |
|------|---------------|---------|
| **开发速度** | ⚡ 快（几秒生成） | 🐌 慢（需要逐个编写） |
| **基础 CRUD** | ✅ 自动生成 | ❌ 手动编写 |
| **复杂查询** | ❌ 不支持 | ✅ 灵活自定义 |
| **代码规范** | ✅ 统一规范 | ⚠️ 取决于开发者 |
| **维护成本** | ⚠️ 重新生成会覆盖 | ✅ 易维护 |

**最佳实践：**
1. 用 Generator 生成基础 CRUD
2. 手动添加复杂的业务查询
3. 将手动方法写在 XML 末尾，并添加注释标记
4. 如果需要重新生成，先备份手动代码

---

## 常见问题

### 1. Generator 找不到表？

**错误：** `Cannot obtain primary key information from the database`

**原因：**
- 数据库连接配置错误
- 表不存在
- 表没有主键

**解决：**
```bash
# 检查表是否存在
mysql -u root -p -e "USE ssm_bootcamp; DESC employee;"

# 检查主键
mysql -u root -p -e "USE ssm_bootcamp; SHOW CREATE TABLE employee;"
```

### 2. 生成的代码重复？

**原因：** XML 文件会追加内容，不会覆盖

**解决：**
- 手动删除旧的 XML 文件
- 或者删除 XML 中重复的内容

### 3. 生成的实体类缺少字段？

**原因：** 数据库表结构和配置不一致

**解决：**
- 检查表结构：`DESC employee;`
- 重新运行 Generator

---

## 总结

MyBatis Generator 是一个强大的代码生成工具，适合：
- ✅ 新项目快速搭建
- ✅ 生成基础 CRUD 代码
- ✅ 统一代码规范

不适合：
- ❌ 已有大量手动代码的项目
- ❌ 频繁修改表结构的项目
- ❌ 需要大量复杂查询的项目

**建议：**
- 在项目初期使用 Generator 快速生成基础代码
- 后续复杂功能手动编写
- 不要在已有代码的基础上重复运行 Generator
