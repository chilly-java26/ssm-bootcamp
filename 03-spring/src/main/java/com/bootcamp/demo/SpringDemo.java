package com.bootcamp.demo;

import com.bootcamp.config.SpringConfig;
import com.bootcamp.entity.Employee;
import com.bootcamp.service.EmployeeService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * Spring + MyBatis + 事务 演示类
 */
public class SpringDemo {

    public static void main(String[] args) {
        // 1. 创建 Spring 容器（基于 Java 配置类）
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(SpringConfig.class);
        
        try {
            // 2. 从容器中获取 EmployeeService（Spring 会自动注入依赖）
            EmployeeService employeeService = context.getBean(EmployeeService.class);
            
            System.out.println("\n========== Spring + MyBatis 演示 ==========\n");
            
            // 3. 测试基本 CRUD 操作
            testBasicCRUD(employeeService);
            
            // 4. 测试事务管理
            testTransaction(employeeService);
            
            // 5. 测试自调用事务失效
            testSelfInvoke(employeeService);
            
            System.out.println("\n========== 演示结束 ==========");
        } finally {
            // 6. 关闭 Spring 容器，释放资源（包括数据源）
            context.close();
        }
    }

    /**
     * 测试基本 CRUD 操作
     */
    private static void testBasicCRUD(EmployeeService employeeService) {
        System.out.println("\n========== 1. 基本 CRUD 操作 ==========\n");
        
        // 新增员工
        Employee newEmployee = new Employee("钱七", "测试部", new BigDecimal("11000"));
        employeeService.addEmployee(newEmployee);
        System.out.println("新增员工的自增主键 ID: " + newEmployee.getId());
        
        // 查询员工
        Employee employee = employeeService.getEmployeeById(newEmployee.getId());
        System.out.println("查询员工: " + employee);
        
        // 更新员工
        employee.setSalary(new BigDecimal("13000"));
        employeeService.updateEmployee(employee);
        
        // 查询所有员工
        List<Employee> allEmployees = employeeService.getAllEmployees();
        System.out.println("\n所有员工数量: " + allEmployees.size());
        allEmployees.forEach(System.out::println);
        
        // 删除员工
        employeeService.deleteEmployee(newEmployee.getId());
    }

    /**
     * 测试事务管理
     */
    private static void testTransaction(EmployeeService employeeService) {
        System.out.println("\n========== 2. 事务管理测试 ==========\n");
        
        // 测试批量新增（事务成功提交）
        System.out.println("--- 测试批量新增（事务提交） ---");
        List<Employee> employees = Arrays.asList(
            new Employee("孙八", "财务部", new BigDecimal("9000")),
            new Employee("周九", "行政部", new BigDecimal("8500"))
        );
        employeeService.batchAddEmployees(employees);
        System.out.println("批量新增成功");
        
        // 测试事务回滚
        System.out.println("\n--- 测试事务回滚 ---");
        Employee errorEmployee = new Employee("赵十", "法务部", new BigDecimal("12000"));
        try {
            employeeService.addEmployeeWithException(errorEmployee);
        } catch (Exception e) {
            System.out.println("捕获异常: " + e.getMessage());
            System.out.println("事务已回滚，员工未插入数据库");
        }
        
        // 验证事务回滚
        List<Employee> afterRollback = employeeService.getAllEmployees();
        boolean exists = afterRollback.stream()
            .anyMatch(emp -> "赵十".equals(emp.getName()));
        System.out.println("验证：员工'赵十'是否存在？" + exists);
    }

    /**
     * 测试自调用事务失效
     */
    private static void testSelfInvoke(EmployeeService employeeService) {
        System.out.println("\n========== 3. 自调用事务失效演示 ==========\n");
        
        Employee testEmployee = new Employee("自调用测试", "研发部", new BigDecimal("15000"));
        employeeService.selfInvokeTest(testEmployee);
        
        System.out.println("\n说明：");
        System.out.println("- selfInvokeTest() 方法内部调用 this.addEmployee()");
        System.out.println("- 这种自调用不会走 Spring 代理，事务和 AOP 都会失效");
        System.out.println("- 解决方案：");
        System.out.println("  1. 将被调用的方法提取到另一个 Service");
        System.out.println("  2. 通过 ApplicationContext 获取代理对象再调用");
        System.out.println("  3. 使用 @Autowired 注入自己（不推荐）");
    }
}
