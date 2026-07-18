package com.example.controller;

import com.example.entity.Employee;
import com.example.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService service;

    @PutMapping("/{id}/salary")
    public Result raiseSalary(@PathVariable("id") Long id, @RequestBody RaiseRequest request) {
        service.raiseSalary(id, request.getAmount());
        return Result.success("加薪成功");
    }
}