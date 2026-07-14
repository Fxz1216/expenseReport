package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.BusinessType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BusinessTypeMapper extends BaseMapper<BusinessType> {
    @Select("SELECT id, type_name, type_code, parent_id, level, sort_order FROM t_business_type " +
            "WHERE status = 1 " +
            "ORDER BY sort_order ASC")
    List<BusinessType> selectAllActive();
}
