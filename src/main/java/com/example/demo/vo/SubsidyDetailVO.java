package com.example.demo.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 详情查询-补助信息详情VO
 */
@Data
public class SubsidyDetailVO {
    /** 补助ID */
    private Long id;
    /** 报销单ID */
    private Long reportId;
    /** 行程ID */
    private Long tripId;
    /** 出行人ID */
    private Long travelerId;
    /** 出行人姓名 */
    private String travelerName;
    /** 出发日期 */
    private String departureDate;
    /** 到达日期 */
    private String arrivalDate;
    /** 补助天数 */
    private Integer subsidyDays;
    /** 行程路线 */
    private String tripRoute;
    /** 补助城市 */
    private String subsidyCity;
    /** 城市类型 */
    private Integer cityType;
    /** 申请金额 */
    private BigDecimal applyAmount;
    /** 补助金额 */
    private BigDecimal subsidyAmount;
    /** 餐费补助金额 */
    private BigDecimal mealAmount;
    /** 交通补助金额 */
    private BigDecimal transportAmount;
    /** 通讯补助金额 */
    private BigDecimal communicationAmount;
    /** 版本号 */
    private Integer version;
    /** 补助日历明细列表 */
    private List<SubsidyCalendarDetailVO> calendarList;
}
