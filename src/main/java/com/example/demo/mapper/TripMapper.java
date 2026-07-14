package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.Trip;
import org.apache.ibatis.annotations.Mapper;

/**
 * 行程 Mapper
 */
@Mapper
public interface TripMapper extends BaseMapper<Trip> {
}
