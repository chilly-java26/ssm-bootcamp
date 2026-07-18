// EmployeeService.java
package com.example.service;

import com.example.entity.Employee;
import com.example.mapper.EmployeeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeMapper mapper;

    @Transactional
    public void raiseSalary(Long id, BigDecimal amount) {
        // 1. 查当前薪资
        Employee emp = mapper.selectById(id);
        System.out.println("当前薪资：" + emp.getSalary());

        // 2. 加薪
        BigDecimal newSalary = emp.getSalary().add(amount);
        mapper.updateSalary(id, newSalary);

        // 3. 确认
        Employee updated = mapper.selectById(id);
        System.out.println("加薪后：" + updated.getSalary());
    }
}