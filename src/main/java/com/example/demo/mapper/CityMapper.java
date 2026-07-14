package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.City;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CityMapper extends BaseMapper<City> {
    @Select("SELECT id, city_name, city_code, city_type FROM t_city " +
            "WHERE status = 1 " +
            "AND (#{keyword} IS NULL OR #{keyword} = '' OR city_name LIKE CONCAT('%', #{keyword}, '%')) " +
            "ORDER BY sort_order ASC")
    List<City> selectListByKeyword(@Param("keyword") String keyword);
}
