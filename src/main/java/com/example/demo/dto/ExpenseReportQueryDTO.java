package com.example.demo.dto;

import lombok.Data;

/**
 * 报销单列表查询请求参数
 */
@Data
public class ExpenseReportQueryDTO {
    /** 当前页码，默认1 */
    private Integer pageNum = 1;
    /** 每页条数，默认20 */
    private Integer pageSize = 20;
    /** 偏移量（自动计算） */
    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
    /** 报销单号（模糊） */
    private String reportNo;
    /** 标题（模糊） */
    private String title;
    /** 事由（模糊） */
    private String travelReason;
    /** 费用归属公司ID（精确） */
    private Long companyId;
    /** 报销部门ID（精确） */
    private Long departmentId;
    /** 报销人ID（精确） */
    private Long reporterId;
    /** 业务类型ID（精确，支持父级查子级） */
    private Long businessTypeId;
    /** 单据状态（1未提交,2审批中,3审批通过,4已完成,5已作废） */
    private Integer status;
}
