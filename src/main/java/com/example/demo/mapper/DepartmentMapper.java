package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.Department;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {
    @Select("SELECT id, department_name, department_code FROM t_department " +
            "WHERE status = 1 " +
            "AND (#{keyword} IS NULL OR #{keyword} = '' OR department_name LIKE CONCAT('%', #{keyword}, '%')) " +
            "ORDER BY sort_order ASC")
    List<Department> selectListByKeyword(@Param("keyword") String keyword);
}
