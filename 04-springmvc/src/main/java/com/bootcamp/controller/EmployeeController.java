package com.bootcamp.controller;

import com.bootcamp.common.Result;
import com.bootcamp.entity.Employee;
import com.bootcamp.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 员工管理 Controller
 * 
 * RESTful 风格接口：
 * - GET     /employees        查询所有员工
 * - GET     /employees/{id}   查询单个员工
 * - POST    /employees        新增员工
 * - PUT     /employees/{id}   更新员工
 * - DELETE  /employees/{id}   删除员工
 */
@RestController
@RequestMapping("/employees")
public class EmployeeController {
    
    @Autowired
    private EmployeeService employeeService;
    
    /**
     * 查询所有员工
     * 
     * GET /employees
     */
    @GetMapping
    public Result<List<Employee>> getAllEmployees() {
        List<Employee> employees = employeeService.getAllEmployees();
        return Result.success(employees);
    }
    
    /**
     * 根据 ID 查询员工
     * 
     * GET /employees/1
     * 
     * @PathVariable：将 URL 路径中的参数绑定到方法参数
     */
    @GetMapping("/{id}")
    public Result<Employee> getEmployeeById(@PathVariable Long id) {
        Employee employee = employeeService.getEmployeeById(id);
        if (employee == null) {
            return Result.error("员工不存在");
        }
        return Result.success(employee);
    }
    
    /**
     * 条件查询员工
     * 
     * GET /employees/search?name=张三&department=研发部&minSalary=10000&maxSalary=20000
     * 
     * @RequestParam：将请求参数绑定到方法参数
     * required = false：参数可选
     */
    @GetMapping("/search")
    public Result<List<Employee>> searchEmployees(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) BigDecimal minSalary,
            @RequestParam(required = false) BigDecimal maxSalary) {
        
        List<Employee> employees = employeeService.searchEmployees(name, department, minSalary, maxSalary);
        return Result.success(employees);
    }
    
    /**
     * 新增员工
     * 
     * POST /employees
     * Content-Type: application/json
     * Body: {"name":"张三","department":"研发部","salary":15000}
     * 
     * @RequestBody：将请求体的 JSON 自动转换为 Java 对象
     */
    @PostMapping
    public Result<Employee> addEmployee(@RequestBody Employee employee) {
        employeeService.addEmployee(employee);
        return Result.success("新增成功", employee);
    }
    
    /**
     * 更新员工
     * 
     * PUT /employees/1
     * Content-Type: application/json
     * Body: {"name":"张三","department":"研发部","salary":18000}
     * 
     * @PathVariable：URL 路径参数
     * @RequestBody：请求体参数
     */
    @PutMapping("/{id}")
    public Result<Employee> updateEmployee(
            @PathVariable Long id, 
            @RequestBody Employee employee) {
        
        employee.setId(id);
        employeeService.updateEmployee(employee);
        return Result.success("更新成功", employee);
    }
    
    /**
     * 删除员工
     * 
     * DELETE /employees/1
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return Result.success("删除成功", null);
    }
    
    /**
     * 批量新增员工
     * 
     * POST /employees/batch
     * Content-Type: application/json
     * Body: [{"name":"张三","department":"研发部","salary":15000}, ...]
     */
    @PostMapping("/batch")
    public Result<List<Employee>> batchAddEmployees(@RequestBody List<Employee> employees) {
        employeeService.batchAddEmployees(employees);
        return Result.success("批量新增成功", employees);
    }
}
