package com.example.demo.dto;

import lombok.Data;

import java.util.List;

/**
 * 报销单新建保存请求参数
 * 对应接口 A.1.2 新建保存报销单
 */
@Data
public class ExpenseReportSaveDTO {
    /** 报销单标题（必填，50字以内） */
    private String title;
    /** 事由（可选，500字以内） */
    private String travelReason;
    /** 报销人ID（必填，数据来源：员工数据表） */
    private Long reporterId;
    /** 部门ID（必填，数据来源：部门数据表） */
    private Long departmentId;
    /** 公司ID（必填，数据来源：公司数据表） */
    private Long companyId;
    /** 业务类型ID（必填，必须为叶子节点） */
    private Long businessTypeId;
    /** 备注（可选，500字以内） */
    private String remark;
    /** 行程列表（可选，新建时可空） */
    private List<TripSaveDTO> trips;
    /** 补助日历列表（可选，新建时可空） */
    private List<SubsidyCalendarSaveDTO> subsidyCalendarList;
}
