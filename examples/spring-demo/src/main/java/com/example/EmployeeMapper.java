// EmployeeMapper.java
package com.example;

import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;

public interface EmployeeMapper {
    Employee selectById(@Param("id") Long id);
    void updateSalary(@Param("id") Long id, @Param("salary") BigDecimal salary);
}