package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Main {
    public static void main(String[] args) throws Exception {
        // 1. 加载驱动
        Class.forName("com.mysql.cj.jdbc.Driver");

        // 2. 获取连接
        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/ssm_bootcamp",
            "root",
            "root"
        );

        // 3. 执行查询
        PreparedStatement ps = conn.prepareStatement(
            "SELECT * FROM employee WHERE id = ?"
        );
        ps.setInt(1, 1);
        ResultSet rs = ps.executeQuery();

        // 4. 处理结果
        if (rs.next()) {
            System.out.println(rs.getString("name"));
        }

        // 5. 关闭资源
        rs.close();
        ps.close();
        conn.close();
    }
}