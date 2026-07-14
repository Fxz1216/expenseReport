package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_city")
public class City {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String cityName;
    private String cityCode;
    private Integer cityType;
    private Integer sortOrder;
    private Integer status;//0:禁用 1:启用
    private LocalDateTime createTime; // Creation time
    private LocalDateTime updateTime; // Update time
}
