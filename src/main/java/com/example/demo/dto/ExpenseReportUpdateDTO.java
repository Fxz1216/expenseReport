package com.example.demo.dto;

import lombok.Data;

import java.util.List;

/**
 * 报销单编辑保存请求参数
 * 对应接口 A.1.3 编辑保存报销单
 */
@Data
public class ExpenseReportUpdateDTO {
    /** 报销单ID（必填） */
    private Long id;
    /** 乐观锁版本号（必填） */
    private Integer version;
    /** 报销单标题（必填，50字以内） */
    private String title;
    /** 事由（可选，500字以内） */
    private String travelReason;
    /** 报销人ID（必填） */
    private Long reporterId;
    /** 部门ID（必填） */
    private Long departmentId;
    /** 公司ID（必填） */
    private Long companyId;
    /** 业务类型ID（必填，必须为叶子节点） */
    private Long businessTypeId;
    /** 备注（可选，500字以内） */
    private String remark;
    /** 行程列表（可选） */
    private List<TripSaveDTO> trips;
    /** 补助日历列表（可选） */
    private List<SubsidyCalendarSaveDTO> subsidyCalendarList;
}
