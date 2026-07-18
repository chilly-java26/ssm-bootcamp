JDBC是什么？
JDBC（Java Database Connectivity）是 Java 定义的一套标准接口，
用来连接和操作数据库。

核心步骤是什么？
DriverManager 获取连接 → 
Connection 建立会话 → 
PreparedStatement 执行 SQL → 
ResultSet 接收结果。

有什么好处？
不同数据库，共用一套API，代码不用动。

为什么学？
MyBatis 底层封装的就是 JDBC。理解 JDBC 的执行链路，才能知道 MyBatis 帮我们做了什么：
为什么 #{} 能防注入（底层就是 PreparedStatement 的 ? 占位符）
为什么连接池重要（JDBC 每次新建和关闭连接开销很大）
为什么需要框架（手动映射结果集、手动关闭资源太繁琐）