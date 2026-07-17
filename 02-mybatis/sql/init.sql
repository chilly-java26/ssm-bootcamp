-- 创建数据库
CREATE DATABASE IF NOT EXISTS ssm_bootcamp DEFAULT CHARACTER SET utf8mb4;

USE ssm_bootcamp;

-- 创建 employee 表
CREATE TABLE IF NOT EXISTS employee (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '员工ID',
    name VARCHAR(50) NOT NULL COMMENT '员工姓名',
    department VARCHAR(50) NOT NULL COMMENT '部门',
    salary DECIMAL(10, 2) NOT NULL COMMENT '薪资'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

-- 插入测试数据
INSERT INTO employee (name, department, salary) VALUES
('张三', '研发部', 15000.00),
('李四', '市场部', 12000.00),
('王五', '研发部', 18000.00),
('赵六', '人力资源部', 10000.00);
