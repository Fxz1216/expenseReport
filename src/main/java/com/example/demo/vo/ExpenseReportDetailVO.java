package com.example.demo.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 报销单详情查询响应VO
 * 包含主表 + 行程 + 补助信息 + 补助日历 + 费用合计
 */
@Data
public class ExpenseReportDetailVO {
    /** 报销单ID */
    private Long id;
    /** 报销单号 */
    private String reportNo;
    /** 报销标题 */
    private String title;
    /** 出差事由 */
    private String travelReason;
    /** 单据状态 */
    private Integer status;
    /** 版本号 */
    private Integer version;
    /** 报销人ID */
    private Long reporterId;
    /** 报销人姓名 */
    private String reporterName;
    /** 部门ID */
    private Long departmentId;
    /** 公司ID */
    private Long companyId;
    /** 业务类型ID */
    private Long businessTypeId;
    /** 备注 */
    private String remark;
    /** 行程列表 */
    private List<TripDetailVO> trips;
    /** 补助信息列表 */
    private List<SubsidyDetailVO> subsidyList;
    /** 补助日历列表 */
    private List<SubsidyCalendarDetailVO> subsidyCalendarList;
    /** 补助总金额 */
    private BigDecimal totalSubsidyAmount;
    /** 餐费补助合计 */
    private BigDecimal mealSubsidyAmount;
    /** 交通补助合计 */
    private BigDecimal transportSubsidyAmount;
    /** 通讯补助合计 */
    private BigDecimal communicationSubsidyAmount;
}
