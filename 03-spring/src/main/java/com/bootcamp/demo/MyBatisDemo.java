package com.bootcamp.demo;

import com.bootcamp.entity.Employee;
import com.bootcamp.mapper.EmployeeMapper;
import com.bootcamp.util.MyBatisUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.ibatis.session.SqlSession;

import java.math.BigDecimal;
import java.util.List;

/**
 * MyBatis 演示类
 * 演示 CRUD + 动态 SQL + 分页查询
 */
public class MyBatisDemo {

    public static void main(String[] args) {
        try {
            // 1. 演示基本 CRUD
            testCRUD();

            // 2. 演示动态 SQL 条件查询（优化：拆分 SqlSession）
            testDynamicSQL();

            // 3. 演示 PageHelper 分页
            testPagination();

            // 4. 演示大批量操作（缓存管理）
            testBatchOperationWithCacheClear();
        } finally {
            // 关闭 MySQL 驱动的 AbandonedConnectionCleanupThread，避免 Maven 警告
            try {
                com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
            } catch (Exception e) {
                // 忽略关闭异常
            }
        }
    }

    /**
     * 演示基本 CRUD 操作
     */
    private static void testCRUD() {
        System.out.println("========== 1. 基本 CRUD 操作 ==========");
        SqlSession sqlSession = MyBatisUtil.getSqlSession();

        try {
            // 获取 Mapper 接口的代理对象
            EmployeeMapper mapper = sqlSession.getMapper(EmployeeMapper.class);

            // 1.1 新增员工
            Employee newEmployee = new Employee("钱七", "测试部", new BigDecimal("11000.00"));
            int insertCount = mapper.insert(newEmployee);
            System.out.println("新增员工数: " + insertCount);
            System.out.println("新增员工的自增主键 ID: " + newEmployee.getId());

            // 提交事务（重要！）
            sqlSession.commit();

            // 1.2 根据 ID 查询
            Employee employee = mapper.selectById(newEmployee.getId());
            System.out.println("查询员工: " + employee);

            // 1.3 更新员工
            employee.setSalary(new BigDecimal("13000.00"));
            int updateCount = mapper.update(employee);
            System.out.println("更新员工数: " + updateCount);
            sqlSession.commit();

            // 1.4 查询所有员工
            List<Employee> allEmployees = mapper.selectAll();
            System.out.println("所有员工数量: " + allEmployees.size());
            allEmployees.forEach(System.out::println);

            // 1.5 删除员工
            int deleteCount = mapper.deleteById(newEmployee.getId());
            System.out.println("删除员工数: " + deleteCount);
            sqlSession.commit();

        } finally {
            // 关闭 SqlSession（释放连接）
            sqlSession.close();
        }
    }

    /**
     * 演示动态 SQL 条件查询
     * 优化：将独立的查询拆分到不同 SqlSession，避免缓存累积
     */
    private static void testDynamicSQL() {
        System.out.println("\n========== 2. 动态 SQL 条件查询 ==========");

        // 2.1 查询研发部的员工
        System.out.println("--- 查询研发部员工 ---");
        try (SqlSession sqlSession = MyBatisUtil.getSqlSession()) {
            EmployeeMapper mapper = sqlSession.getMapper(EmployeeMapper.class);
            List<Employee> rdEmployees = mapper.selectByCondition(null, "研发部", null, null);
            rdEmployees.forEach(System.out::println);
        }  // 自动关闭，释放缓存

        // 2.2 查询薪资在 12000-18000 之间的员工
        System.out.println("\n--- 查询薪资 12000-18000 的员工 ---");
        try (SqlSession sqlSession = MyBatisUtil.getSqlSession()) {
            EmployeeMapper mapper = sqlSession.getMapper(EmployeeMapper.class);
            List<Employee> salaryRangeEmployees = mapper.selectByCondition(
                    null, null, new BigDecimal("12000"), new BigDecimal("18000")
            );
            salaryRangeEmployees.forEach(System.out::println);
        }

        // 2.3 组合条件：姓名包含"王"且薪资 >= 15000
        System.out.println("\n--- 姓名包含'王'且薪资 >= 15000 ---");
        try (SqlSession sqlSession = MyBatisUtil.getSqlSession()) {
            EmployeeMapper mapper = sqlSession.getMapper(EmployeeMapper.class);
            List<Employee> combinedEmployees = mapper.selectByCondition(
                    "王", null, new BigDecimal("15000"), null
            );
            combinedEmployees.forEach(System.out::println);
        }

        // 2.4 无条件查询（相当于 selectAll）
        System.out.println("\n--- 无条件查询 ---");
        try (SqlSession sqlSession = MyBatisUtil.getSqlSession()) {
            EmployeeMapper mapper = sqlSession.getMapper(EmployeeMapper.class);
            List<Employee> noConditionEmployees = mapper.selectByCondition(null, null, null, null);
            System.out.println("查询到 " + noConditionEmployees.size() + " 条记录");
        }
    }

    /**
     * 演示 PageHelper 分页查询
     */
    private static void testPagination() {
        System.out.println("\n========== 3. PageHelper 分页查询 ==========");
        SqlSession sqlSession = MyBatisUtil.getSqlSession();

        try {
            EmployeeMapper mapper = sqlSession.getMapper(EmployeeMapper.class);

            // 3.1 第一页，每页 2 条
            System.out.println("--- 第 1 页，每页 2 条 ---");
            PageHelper.startPage(1, 2);
            List<Employee> page1 = mapper.selectAll();
            PageInfo<Employee> pageInfo1 = new PageInfo<>(page1);
            
            System.out.println("当前页: " + pageInfo1.getPageNum());
            System.out.println("每页显示: " + pageInfo1.getPageSize());
            System.out.println("总记录数: " + pageInfo1.getTotal());
            System.out.println("总页数: " + pageInfo1.getPages());
            System.out.println("是否第一页: " + pageInfo1.isIsFirstPage());
            System.out.println("是否最后一页: " + pageInfo1.isIsLastPage());
            page1.forEach(System.out::println);

            // 3.2 第二页，每页 2 条
            System.out.println("\n--- 第 2 页，每页 2 条 ---");
            PageHelper.startPage(2, 2);
            List<Employee> page2 = mapper.selectAll();
            PageInfo<Employee> pageInfo2 = new PageInfo<>(page2);
            
            System.out.println("当前页: " + pageInfo2.getPageNum());
            System.out.println("是否第一页: " + pageInfo2.isIsFirstPage());
            System.out.println("是否最后一页: " + pageInfo2.isIsLastPage());
            page2.forEach(System.out::println);

            // 3.3 分页 + 条件查询
            System.out.println("\n--- 分页查询研发部员工 ---");
            PageHelper.startPage(1, 10);
            List<Employee> rdPage = mapper.selectByCondition(null, "研发部", null, null);
            PageInfo<Employee> rdPageInfo = new PageInfo<>(rdPage);
            System.out.println("研发部总人数: " + rdPageInfo.getTotal());
            rdPage.forEach(System.out::println);

        } finally {
            sqlSession.close();
        }
    }

    /**
     * 演示大批量操作时的缓存管理
     */
    private static void testBatchOperationWithCacheClear() {
        System.out.println("\n========== 4. 大批量操作缓存管理 ==========");
        SqlSession sqlSession = MyBatisUtil.getSqlSession();

        try {
            EmployeeMapper mapper = sqlSession.getMapper(EmployeeMapper.class);

            // 模拟批量插入 100 条数据
            System.out.println("--- 批量插入演示 ---");
            for (int i = 1; i <= 100; i++) {
                Employee emp = new Employee(
                        "批量员工" + i,
                        "测试部",
                        new BigDecimal("8000")
                );
                mapper.insert(emp);

                // 每 20 条清空一次缓存，防止内存溢出
                if (i % 20 == 0) {
                    sqlSession.commit();        // 提交事务
                    sqlSession.clearCache();    // 清空一级缓存
                    System.out.println("已插入 " + i + " 条，清空缓存");
                }
            }

            // 最后一次提交
            sqlSession.commit();
            System.out.println("批量插入完成");

            // 查询验证
            List<Employee> allEmployees = mapper.selectAll();
            System.out.println("当前总记录数: " + allEmployees.size());

            // 清理测试数据
            System.out.println("\n--- 清理测试数据 ---");
            for (Employee emp : allEmployees) {
                if (emp.getName().startsWith("批量员工")) {
                    mapper.deleteById(emp.getId());
                }
            }
            sqlSession.commit();
            System.out.println("测试数据清理完成");

        } finally {
            sqlSession.close();
        }
    }
}
