package com.bootcamp.mapper;

import com.bootcamp.entity.Employee;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 员工 Mapper 接口
 * MyBatis 会为这个接口生成动态代理对象
 */
public interface EmployeeMapper {

    /**
     * 新增员工
     */
    int insert(Employee employee);

    /**
     * 根据 ID 删除员工
     */
    int deleteById(Long id);

    /**
     * 更新员工信息
     */
    int update(Employee employee);

    /**
     * 根据 ID 查询员工
     */
    Employee selectById(Long id);

    /**
     * 查询所有员工
     */
    List<Employee> selectAll();

    /**
     * 条件查询（动态 SQL）
     * @param name 员工姓名（可选）
     * @param department 部门（可选）
     * @param minSalary 最低薪资（可选）
     * @param maxSalary 最高薪资（可选）
     */
    List<Employee> selectByCondition(
            @Param("name") String name,
            @Param("department") String department,
            @Param("minSalary") BigDecimal minSalary,
            @Param("maxSalary") BigDecimal maxSalary
    );
}
