package com.example.demo.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 报销单列表查询响应VO
 */
@Data
public class ExpenseReportVO {
    private Long id;
    /** 报销单号 */
    private String reportNo;
    /** 单据状态：1未提交,2审批中,3审批通过,4已完成,5已作废 */
    private Integer status;
    /** 报销人姓名 */
    private String reporterName;
    /** 报销人工号 */
    private String reporterNo;
    /** 报销部门名称 */
    private String departmentName;
    /** 报销部门编号 */
    private String departmentNo;
    /** 费用归属公司名称 */
    private String companyName;
    /** 业务类型名称 */
    private String businessTypeName;
    /** 报销标题 */
    private String title;
    /** 报销事由 */
    private String travelReason;
    /** 补助总金额 */
    private BigDecimal totalSubsidyAmount;
    /** 创建时间 */
    private LocalDateTime createTime;
}
