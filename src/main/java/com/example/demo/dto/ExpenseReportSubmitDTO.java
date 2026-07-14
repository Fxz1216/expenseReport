package com.example.demo.dto;

import lombok.Data;

import java.util.List;

/**
 * 报销单提交DTO - 用于单据提交
 */
@Data
public class ExpenseReportSubmitDTO {
    /** 报销单ID（必填） */
    private Long id;
    /** 版本号（乐观锁，必填） */
    private Integer version;
    /** 补助日历完整数据（必填，后端核算校验用） */
    private List<SubsidyCalendarSaveDTO> subsidyCalendarList;
}