package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.Employee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {
    @Select("SELECT id, employee_name, employee_code, department_id FROM t_employee " +
            "WHERE status = 1 " +
            "AND (#{departmentId} IS NULL OR department_id = #{departmentId}) " +
            "AND (#{keyword} IS NULL OR #{keyword} = '' OR employee_name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR employee_code LIKE CONCAT('%', #{keyword}, '%')) " +
            "ORDER BY sort_order ASC")
    List<Employee> selectListByDeptAndKeyword(@Param("departmentId") Long departmentId, @Param("keyword") String keyword);
}
