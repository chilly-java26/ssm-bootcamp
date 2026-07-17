package com.bootcamp.service;

import com.bootcamp.config.SpringConfig;
import com.bootcamp.entity.Employee;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * EmployeeService 集成测试
 * 
 * @RunWith(SpringJUnit4ClassRunner.class) 表示使用 Spring 的测试运行器
 * @ContextConfiguration 指定 Spring 配置类
 * @Transactional 表示测试方法运行在事务中，测试完成后自动回滚
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = SpringConfig.class)
@Transactional  // 测试方法自动回滚，不影响数据库
public class EmployeeServiceTest {

    @Autowired
    private EmployeeService employeeService;

    private Employee testEmployee;

    @Before
    public void setUp() {
        System.out.println("\n========== 测试开始 ==========");
        testEmployee = new Employee("测试员工", "测试部", new BigDecimal("10000"));
    }

    @After
    public void tearDown() {
        System.out.println("========== 测试结束（事务已回滚）==========\n");
    }

    /**
     * 测试新增员工
     */
    @Test
    public void testAddEmployee() {
        System.out.println("\n--- 测试新增员工 ---");
        
        employeeService.addEmployee(testEmployee);
        
        Assert.assertNotNull("员工 ID 应该自动生成", testEmployee.getId());
        System.out.println("新增员工 ID: " + testEmployee.getId());
        
        // 验证是否插入成功
        Employee saved = employeeService.getEmployeeById(testEmployee.getId());
        Assert.assertNotNull("应该能查询到新增的员工", saved);
        Assert.assertEquals("姓名应该一致", testEmployee.getName(), saved.getName());
    }

    /**
     * 测试更新员工
     */
    @Test
    public void testUpdateEmployee() {
        System.out.println("\n--- 测试更新员工 ---");
        
        // 先新增
        employeeService.addEmployee(testEmployee);
        Long employeeId = testEmployee.getId();
        
        // 更新薪资
        testEmployee.setSalary(new BigDecimal("15000"));
        employeeService.updateEmployee(testEmployee);
        
        // 验证更新结果
        Employee updated = employeeService.getEmployeeById(employeeId);
        Assert.assertEquals("薪资应该更新为 15000", 
            new BigDecimal("15000.00"), updated.getSalary());
    }

    /**
     * 测试删除员工
     */
    @Test
    public void testDeleteEmployee() {
        System.out.println("\n--- 测试删除员工 ---");
        
        // 先新增
        employeeService.addEmployee(testEmployee);
        Long employeeId = testEmployee.getId();
        
        // 删除
        employeeService.deleteEmployee(employeeId);
        
        // 验证删除结果
        Employee deleted = employeeService.getEmployeeById(employeeId);
        Assert.assertNull("员工应该已被删除", deleted);
    }

    /**
     * 测试查询所有员工
     */
    @Test
    public void testGetAllEmployees() {
        System.out.println("\n--- 测试查询所有员工 ---");
        
        List<Employee> employees = employeeService.getAllEmployees();
        Assert.assertNotNull("结果不应该为 null", employees);
        Assert.assertTrue("应该有初始数据", employees.size() > 0);
        
        System.out.println("查询到 " + employees.size() + " 名员工");
        employees.forEach(System.out::println);
    }

    /**
     * 测试条件查询
     */
    @Test
    public void testSearchEmployees() {
        System.out.println("\n--- 测试条件查询 ---");
        
        // 按部门查询
        List<Employee> rdEmployees = employeeService.searchEmployees(
            null, "研发部", null, null
        );
        System.out.println("研发部员工数: " + rdEmployees.size());
        rdEmployees.forEach(System.out::println);
        
        // 按薪资范围查询
        List<Employee> highSalaryEmployees = employeeService.searchEmployees(
            null, null, new BigDecimal("15000"), null
        );
        System.out.println("\n薪资 >= 15000 的员工数: " + highSalaryEmployees.size());
        highSalaryEmployees.forEach(System.out::println);
    }

    /**
     * 测试批量新增（事务提交）
     */
    @Test
    public void testBatchAddEmployees() {
        System.out.println("\n--- 测试批量新增 ---");
        
        List<Employee> employees = Arrays.asList(
            new Employee("批量1", "部门A", new BigDecimal("8000")),
            new Employee("批量2", "部门B", new BigDecimal("9000")),
            new Employee("批量3", "部门C", new BigDecimal("10000"))
        );
        
        employeeService.batchAddEmployees(employees);
        
        // 验证所有员工都有 ID（说明都插入成功）
        for (Employee emp : employees) {
            Assert.assertNotNull("员工应该有自增主键", emp.getId());
        }
        
        System.out.println("批量新增 " + employees.size() + " 名员工成功");
    }

    /**
     * 测试事务回滚
     * 
     * 预期：addEmployeeWithException 会抛异常，事务回滚，员工不会插入数据库
     * 
     * 说明：由于测试类本身带有 @Transactional，这个测试验证的是：
     * 1. 当内部方法抛出异常时，整个事务会被标记为回滚
     * 2. 但因为在同一个测试事务中，可能还能查到刚插入的数据（在事务缓存中）
     * 3. 测试结束后，外层测试事务会回滚，所有数据都不会真正提交到数据库
     */
    @Test
    public void testTransactionRollback() {
        System.out.println("\n--- 测试事务回滚 ---");
        
        Employee errorEmployee = new Employee("异常员工", "测试部", new BigDecimal("12000"));
        
        try {
            employeeService.addEmployeeWithException(errorEmployee);
            Assert.fail("应该抛出异常");
        } catch (RuntimeException e) {
            System.out.println("捕获异常: " + e.getMessage());
            System.out.println("✅ 事务回滚：异常抛出后，事务被标记为回滚");
        }
        
        System.out.println("\n说明：");
        System.out.println("- addEmployeeWithException() 内部插入数据后抛出异常");
        System.out.println("- Spring 事务管理器捕获到 RuntimeException，标记事务回滚");
        System.out.println("- 由于测试方法本身也在事务中，整个测试事务会在方法结束后回滚");
        System.out.println("- 实际生产环境中，事务回滚会导致数据不会提交到数据库");
    }

    /**
     * 测试只读事务
     * 只读事务可以提高查询性能
     */
    @Test
    public void testReadOnlyTransaction() {
        System.out.println("\n--- 测试只读事务 ---");
        
        List<Employee> employees = employeeService.getAllEmployees();
        Assert.assertNotNull("查询结果不应该为 null", employees);
        
        System.out.println("只读事务查询到 " + employees.size() + " 名员工");
        System.out.println("说明：只读事务不会开启写锁，提高并发性能");
    }

    /**
     * 测试自调用事务失效
     * 
     * 说明：这个测试不会真正验证事务失效，只是演示自调用的场景
     */
    @Test
    public void testSelfInvoke() {
        System.out.println("\n--- 测试自调用 ---");
        
        Employee selfInvokeEmployee = new Employee("自调用", "研发部", new BigDecimal("15000"));
        employeeService.selfInvokeTest(selfInvokeEmployee);
        
        System.out.println("\n说明：");
        System.out.println("- selfInvokeTest() 内部调用 this.addEmployee()");
        System.out.println("- 自调用不会走 Spring 代理，AOP 日志切面会失效");
        System.out.println("- 如果 selfInvokeTest() 没有 @Transactional，内部调用的事务也会失效");
    }
}
