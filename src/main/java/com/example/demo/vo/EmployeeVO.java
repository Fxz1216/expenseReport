package com.example.demo.vo;

import lombok.Data;

/**
 * 员工下拉项VO
 */
@Data
public class EmployeeVO {
    private long id;
    private String name;
    private String code;
    private Long departmentId;
}
