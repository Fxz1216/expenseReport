package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_business_type")
public class BusinessType {
    @TableId(type = IdType.AUTO)
    private  Long id;
    private String typeName;
    private String typeCode;
    private Long parentId;
    private Integer level;
    private Integer sortOrder;
    private Integer status;//0:禁用 1:启用
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
