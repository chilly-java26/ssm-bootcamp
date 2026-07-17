package com.bootcamp.jdbc;

import com.bootcamp.entity.Employee;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC 原生操作演示
 * 目的：感受 JDBC 的繁琐和痛点，理解为什么需要 MyBatis
 */
public class JdbcDemo {

    // 数据库连接配置（硬编码，不灵活）
    private static final String URL = "jdbc:mysql://localhost:3306/ssm_bootcamp?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "root";

    /**
     * 方式1：使用 PreparedStatement 查询所有员工（安全，防 SQL 注入）
     */
    public static List<Employee> queryAllWithPreparedStatement() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Employee> employees = new ArrayList<>();

        try {
            // 1. 加载驱动（MySQL 8.0+ 可省略，但为了演示完整性保留）
            Class.forName("com.mysql.cj.jdbc.Driver");

            // 2. 获取连接
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("数据库连接成功: " + conn);

            // 3. 创建 PreparedStatement（预编译 SQL）
            String sql = "SELECT id, name, department, salary FROM employee";
            pstmt = conn.prepareStatement(sql);

            // 4. 执行查询
            rs = pstmt.executeQuery();

            // 5. 手动映射结果集（痛点1：每个字段都要手动 get）
            while (rs.next()) {
                Employee emp = new Employee();
                emp.setId(rs.getLong("id"));
                emp.setName(rs.getString("name"));
                emp.setDepartment(rs.getString("department"));
                emp.setSalary(rs.getBigDecimal("salary"));
                employees.add(emp);
            }

        } catch (ClassNotFoundException e) {
            System.err.println("MySQL 驱动未找到");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("数据库操作失败");
            e.printStackTrace();
        } finally {
            // 6. 手动关闭资源（痛点2：必须按顺序关闭，漏关会导致连接泄漏）
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
                System.out.println("资源已关闭");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return employees;
    }

    /**
     * 方式2：按部门查询员工（使用 ? 占位符）
     */
    public static List<Employee> queryByDepartmentSafe(String department) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Employee> employees = new ArrayList<>();

        try {
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);

            // 使用 ? 占位符，防止 SQL 注入
            String sql = "SELECT id, name, department, salary FROM employee WHERE department = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, department);  // 参数从 1 开始

            rs = pstmt.executeQuery();

            while (rs.next()) {
                Employee emp = new Employee();
                emp.setId(rs.getLong("id"));
                emp.setName(rs.getString("name"));
                emp.setDepartment(rs.getString("department"));
                emp.setSalary(rs.getBigDecimal("salary"));
                employees.add(emp);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return employees;
    }

    /**
     * 方式3：使用 Statement 拼接字符串（危险！存在 SQL 注入风险）
     */
    public static List<Employee> queryByDepartmentUnsafe(String department) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<Employee> employees = new ArrayList<>();

        try {
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);

            // 直接拼接字符串（危险！）
            String sql = "SELECT id, name, department, salary FROM employee WHERE department = '" + department + "'";
            System.out.println("执行的 SQL: " + sql);

            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Employee emp = new Employee();
                emp.setId(rs.getLong("id"));
                emp.setName(rs.getString("name"));
                emp.setDepartment(rs.getString("department"));
                emp.setSalary(rs.getBigDecimal("salary"));
                employees.add(emp);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return employees;
    }

    public static void main(String[] args) {
        try {
            System.out.println("========== 1. 使用 PreparedStatement 查询所有员工 ==========");
            List<Employee> allEmployees = queryAllWithPreparedStatement();
            allEmployees.forEach(System.out::println);

            System.out.println("\n========== 2. 使用 PreparedStatement 按部门查询（安全） ==========");
            List<Employee> rdEmployees = queryByDepartmentSafe("研发部");
            rdEmployees.forEach(System.out::println);

            System.out.println("\n========== 3. 使用 Statement 拼接字符串（正常查询） ==========");
            List<Employee> marketEmployees = queryByDepartmentUnsafe("市场部");
            marketEmployees.forEach(System.out::println);

            System.out.println("\n========== 4. SQL 注入演示（输入恶意参数） ==========");
            // 输入：' OR '1'='1
            // 实际执行的 SQL 变成：SELECT * FROM employee WHERE department = '' OR '1'='1'
            // 结果：返回所有员工（绕过了条件）
            String maliciousInput = "' OR '1'='1";
            List<Employee> injectedResult = queryByDepartmentUnsafe(maliciousInput);
            System.out.println("注入后返回的记录数: " + injectedResult.size());
            injectedResult.forEach(System.out::println);

            System.out.println("\n========== 5. 用 PreparedStatement 尝试相同输入（防注入） ==========");
            List<Employee> safeResult = queryByDepartmentSafe("' OR '1'='1");
            System.out.println("安全查询返回的记录数: " + safeResult.size());  // 应该是 0
        } finally {
            // 关闭 MySQL 驱动的 AbandonedConnectionCleanupThread，避免 Maven 警告
            try {
                com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
            } catch (Exception e) {
                // 忽略关闭异常
            }
        }
    }
}
