package com.bootcamp.service;

import com.bootcamp.entity.Employee;
import com.bootcamp.mapper.EmployeeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 员工服务类
 * 
 * @Service 表示这是一个服务层组件，Spring 会自动创建其实例
 * @Transactional 表示类中的所有方法都启用事务管理
 */
@Service
@Transactional
public class EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 新增员工
     */
    public void addEmployee(Employee employee) {
        employeeMapper.insert(employee);
        System.out.println("新增员工: " + employee);
    }

    /**
     * 根据 ID 删除员工
     */
    public void deleteEmployee(Long id) {
        employeeMapper.deleteById(id);
        System.out.println("删除员工 ID: " + id);
    }

    /**
     * 更新员工信息
     */
    public void updateEmployee(Employee employee) {
        employeeMapper.update(employee);
        System.out.println("更新员工: " + employee);
    }

    /**
     * 根据 ID 查询员工
     */
    @Transactional(readOnly = true)  // 只读事务，优化性能
    public Employee getEmployeeById(Long id) {
        return employeeMapper.selectById(id);
    }

    /**
     * 查询所有员工
     */
    @Transactional(readOnly = true)
    public List<Employee> getAllEmployees() {
        return employeeMapper.selectAll();
    }

    /**
     * 条件查询
     */
    @Transactional(readOnly = true)
    public List<Employee> searchEmployees(String name, String department, 
                                         BigDecimal minSalary, BigDecimal maxSalary) {
        return employeeMapper.selectByCondition(name, department, minSalary, maxSalary);
    }

    /**
     * 批量新增员工（演示事务）
     * 如果中途抛异常，所有操作会回滚
     */
    public void batchAddEmployees(List<Employee> employees) {
        for (Employee employee : employees) {
            employeeMapper.insert(employee);
            System.out.println("批量新增: " + employee);
        }
    }

    /**
     * 事务测试：新增员工后抛异常
     * 预期：事务回滚，员工不会被插入数据库
     */
    public void addEmployeeWithException(Employee employee) {
        employeeMapper.insert(employee);
        System.out.println("新增员工: " + employee);
        
        // 故意抛出异常，触发事务回滚
        throw new RuntimeException("模拟业务异常，触发事务回滚");
    }

    /**
     * 自调用场景：演示事务失效
     * 
     * 问题：在同一个类中，方法 A 调用方法 B，方法 B 的 @Transactional 会失效
     * 原因：Spring AOP 基于代理，自调用不会走代理对象，直接调用目标对象方法
     */
    public void selfInvokeTest(Employee employee) {
        System.out.println("=== 自调用测试 ===");
        System.out.println("外层方法没有 @Transactional");
        
        // 直接调用本类的 addEmployee 方法（自调用）
        // 预期：事务不会生效
        this.addEmployee(employee);
    }

    /**
     * 正确的调用方式：通过注入的代理对象调用
     * 需要在测试类中通过 Spring 容器获取 Service，然后调用此方法
     */
    public void correctInvokeTest(Employee employee) {
        System.out.println("=== 正确调用测试 ===");
        System.out.println("通过 Spring 代理对象调用");
        addEmployee(employee);
    }
}
