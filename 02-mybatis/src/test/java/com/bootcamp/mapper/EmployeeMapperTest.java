package com.bootcamp.mapper;

import com.bootcamp.entity.Employee;
import com.bootcamp.util.MyBatisUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.ibatis.session.SqlSession;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.Assert.*;

/**
 * EmployeeMapper 单元测试
 * 测试所有 Mapper 方法
 */
public class EmployeeMapperTest {

    private SqlSession sqlSession;
    private EmployeeMapper mapper;

    @Before
    public void setUp() {
        // 每个测试方法执行前都会调用
        sqlSession = MyBatisUtil.getSqlSession();
        mapper = sqlSession.getMapper(EmployeeMapper.class);
    }

    @After
    public void tearDown() {
        // 每个测试方法执行后都会调用
        if (sqlSession != null) {
            sqlSession.close();
        }
    }

    @Test
    public void testInsert() {
        System.out.println("========== 测试新增员工 ==========");
        Employee employee = new Employee("测试员工", "测试部", new BigDecimal("9000.00"));
        
        int count = mapper.insert(employee);
        sqlSession.commit();
        
        assertEquals(1, count);
        assertNotNull(employee.getId());  // 验证主键回填
        System.out.println("新增成功，ID: " + employee.getId());
    }

    @Test
    public void testDeleteById() {
        System.out.println("========== 测试删除员工 ==========");
        // 先新增一个员工
        Employee employee = new Employee("待删除员工", "测试部", new BigDecimal("8000.00"));
        mapper.insert(employee);
        sqlSession.commit();
        
        Long id = employee.getId();
        System.out.println("新增员工 ID: " + id);
        
        // 删除
        int count = mapper.deleteById(id);
        sqlSession.commit();
        
        assertEquals(1, count);
        
        // 验证删除成功
        Employee deleted = mapper.selectById(id);
        assertNull(deleted);
        System.out.println("删除成功");
    }

    @Test
    public void testUpdate() {
        System.out.println("========== 测试更新员工 ==========");
        // 先新增一个员工
        Employee employee = new Employee("待更新员工", "测试部", new BigDecimal("10000.00"));
        mapper.insert(employee);
        sqlSession.commit();
        
        // 更新
        employee.setName("已更新员工");
        employee.setSalary(new BigDecimal("12000.00"));
        int count = mapper.update(employee);
        sqlSession.commit();
        
        assertEquals(1, count);
        
        // 验证更新成功
        Employee updated = mapper.selectById(employee.getId());
        assertEquals("已更新员工", updated.getName());
        assertEquals(0, new BigDecimal("12000.00").compareTo(updated.getSalary()));
        System.out.println("更新后: " + updated);
    }

    @Test
    public void testSelectById() {
        System.out.println("========== 测试根据 ID 查询 ==========");
        // 查询初始数据中的员工（假设 ID=1 存在）
        Employee employee = mapper.selectById(1L);
        
        assertNotNull(employee);
        assertEquals(Long.valueOf(1L), employee.getId());
        System.out.println("查询结果: " + employee);
    }

    @Test
    public void testSelectAll() {
        System.out.println("========== 测试查询所有员工 ==========");
        List<Employee> employees = mapper.selectAll();
        
        assertNotNull(employees);
        assertTrue(employees.size() > 0);
        System.out.println("查询到 " + employees.size() + " 条记录");
        employees.forEach(System.out::println);
    }

    @Test
    public void testSelectByCondition_Department() {
        System.out.println("========== 测试条件查询：按部门 ==========");
        List<Employee> employees = mapper.selectByCondition(null, "研发部", null, null);
        
        assertNotNull(employees);
        assertTrue(employees.size() > 0);
        
        // 验证查询结果都是研发部
        for (Employee emp : employees) {
            assertEquals("研发部", emp.getDepartment());
        }
        
        System.out.println("研发部员工数: " + employees.size());
        employees.forEach(System.out::println);
    }

    @Test
    public void testSelectByCondition_SalaryRange() {
        System.out.println("========== 测试条件查询：按薪资范围 ==========");
        BigDecimal minSalary = new BigDecimal("12000");
        BigDecimal maxSalary = new BigDecimal("18000");
        
        List<Employee> employees = mapper.selectByCondition(null, null, minSalary, maxSalary);
        
        assertNotNull(employees);
        
        // 验证查询结果的薪资都在范围内
        for (Employee emp : employees) {
            assertTrue(emp.getSalary().compareTo(minSalary) >= 0);
            assertTrue(emp.getSalary().compareTo(maxSalary) <= 0);
        }
        
        System.out.println("薪资 12000-18000 的员工数: " + employees.size());
        employees.forEach(System.out::println);
    }

    @Test
    public void testSelectByCondition_NameLike() {
        System.out.println("========== 测试条件查询：按姓名模糊查询 ==========");
        List<Employee> employees = mapper.selectByCondition("张", null, null, null);
        
        assertNotNull(employees);
        
        // 验证查询结果的姓名都包含"张"
        for (Employee emp : employees) {
            assertTrue(emp.getName().contains("张"));
        }
        
        System.out.println("姓名包含'张'的员工数: " + employees.size());
        employees.forEach(System.out::println);
    }

    @Test
    public void testSelectByCondition_Combined() {
        System.out.println("========== 测试条件查询：组合条件 ==========");
        List<Employee> employees = mapper.selectByCondition(
                null, "研发部", new BigDecimal("15000"), null
        );
        
        assertNotNull(employees);
        
        // 验证查询结果符合组合条件
        for (Employee emp : employees) {
            assertEquals("研发部", emp.getDepartment());
            assertTrue(emp.getSalary().compareTo(new BigDecimal("15000")) >= 0);
        }
        
        System.out.println("研发部且薪资 >= 15000 的员工数: " + employees.size());
        employees.forEach(System.out::println);
    }

    @Test
    public void testSelectByCondition_NoCondition() {
        System.out.println("========== 测试条件查询：无条件（查询全部） ==========");
        List<Employee> employees = mapper.selectByCondition(null, null, null, null);
        
        assertNotNull(employees);
        assertTrue(employees.size() > 0);
        System.out.println("查询到 " + employees.size() + " 条记录");
    }

    @Test
    public void testPagination() {
        System.out.println("========== 测试分页查询 ==========");
        
        // 第 1 页，每页 2 条
        PageHelper.startPage(1, 2);
        List<Employee> page1 = mapper.selectAll();
        PageInfo<Employee> pageInfo1 = new PageInfo<>(page1);
        
        assertEquals(1, pageInfo1.getPageNum());
        assertEquals(2, pageInfo1.getPageSize());
        assertTrue(pageInfo1.getTotal() > 0);
        assertTrue(pageInfo1.isIsFirstPage());
        
        System.out.println("第 1 页，共 " + pageInfo1.getTotal() + " 条记录");
        page1.forEach(System.out::println);
        
        // 第 2 页，每页 2 条
        PageHelper.startPage(2, 2);
        List<Employee> page2 = mapper.selectAll();
        PageInfo<Employee> pageInfo2 = new PageInfo<>(page2);
        
        assertEquals(2, pageInfo2.getPageNum());
        assertFalse(pageInfo2.isIsFirstPage());
        
        System.out.println("第 2 页:");
        page2.forEach(System.out::println);
    }

    @Test
    public void testPaginationWithCondition() {
        System.out.println("========== 测试分页 + 条件查询 ==========");
        
        PageHelper.startPage(1, 10);
        List<Employee> employees = mapper.selectByCondition(null, "研发部", null, null);
        PageInfo<Employee> pageInfo = new PageInfo<>(employees);
        
        assertNotNull(employees);
        System.out.println("研发部总人数: " + pageInfo.getTotal());
        System.out.println("当前页记录数: " + employees.size());
        employees.forEach(System.out::println);
    }
}
