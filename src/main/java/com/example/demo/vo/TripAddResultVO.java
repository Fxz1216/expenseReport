package com.example.demo.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 行程新增/编辑出参
 * 对应接口 3.1 TRIP_ADD, 3.2 TRIP_UPDATE
 */
@Data
public class TripAddResultVO {

    /** 行程ID */
    private Long tripId;

    /** 补助汇总列表（每个出行日期一条） */
    private List<SubsidySummaryVO> subsidyList;

    /** 补助日历明细列表 */
    private List<SubsidyCalendarDetailVO> subsidyCalendarList;

    /** 补助总金额（餐费+交通+通讯） */
    private BigDecimal totalSubsidyAmount;

    /** 餐费补助金额 */
    private BigDecimal mealSubsidyAmount;

    /** 交通补助金额 */
    private BigDecimal transportSubsidyAmount;

    /** 通讯补助金额 */
    private BigDecimal communicationSubsidyAmount;

    /**
     * 补助汇总内部类（按行程+出行日期汇总）
     */
    @Data
    public static class SubsidySummaryVO {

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

        /** 行程路线（出发城市-到达城市） */
        private String tripRoute;

        /** 补助城市 */
        private String subsidyCity;

        /** 城市类型（国内/国际） */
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
    }
}
