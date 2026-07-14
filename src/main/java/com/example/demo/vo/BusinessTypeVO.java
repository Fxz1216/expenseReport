package com.example.demo.vo;

import lombok.Data;

import java.util.List;

@Data
public class BusinessTypeVO {
    /** 业务类型ID */
    private Long id;
    /** 业务类型名称 */
    private String name;
    /** 子类型列表（递归结构） */
    private List<BusinessTypeVO> children;
    /** 是否叶子节点（最末级） */
    private Boolean leaf;
}
