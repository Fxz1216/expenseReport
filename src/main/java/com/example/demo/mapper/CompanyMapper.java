package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.Company;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CompanyMapper extends BaseMapper<Company> {
    @Select("SELECT id, company_name, company_code FROM t_company " +
            "WHERE status = 1 " +
            "AND (#{keyword} IS NULL OR #{keyword} = '' OR company_name LIKE CONCAT('%', #{keyword}, '%')) " +
            "ORDER BY sort_order ASC")
    List<Company> selectListByKeyword(@Param("keyword") String keyword);
}
