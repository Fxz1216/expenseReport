package com.example.demo.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 详情查询-补助日历详情VO
 */
@Data
public class SubsidyCalendarDetailVO {
    /** 补助日历ID */
    private Long id;
    /** 报销单ID */
    private Long reportId;
    /** 补助ID */
    private Long subsidyId;
    /** 日历日期 */
    private String calendarDate;
    /** 星期几 1=周一 7=周日 */
    private Integer weekDay;
    /** 餐费是否选中 */
    private Boolean mealSelected;
    /** 餐费标准 */
    private BigDecimal mealStandard;
    /** 餐费金额 */
    private BigDecimal mealAmount;
    /** 交通是否选中 */
    private Boolean transportSelected;
    /** 交通标准 */
    private BigDecimal transportStandard;
    /** 交通金额 */
    private BigDecimal transportAmount;
    /** 通讯是否选中 */
    private Boolean communicationSelected;
    /** 通讯标准 */
    private BigDecimal communicationStandard;
    /** 通讯金额 */
    private BigDecimal communicationAmount;
    /** 版本号 */
    private Integer version;
}
