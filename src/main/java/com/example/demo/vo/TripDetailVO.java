package com.example.demo.vo;

import lombok.Data;

/**
 * 详情查询-行程详情VO
 */
@Data
public class TripDetailVO {
    /**
     * 行程ID
     */
    private Long id;
    /**
     * 出行人ID
     */
    private Long travelerId;
    /**
     * 出行人姓名
     */
    private String travelerName;
    /**
     * 出发城市ID
     */
    private Long departureCityId;
    /**
     * 出发城市名称
     */
    private String departureCityName;
    /**
     * 到达城市ID
     */
    private Long arrivalCityId;
    /**
     * 到达城市名称
     */
    private String arrivalCityName;
    /**
     * 出发日期
     */
    private String departureDate;
    /**
     * 到达日期
     */
    private String arrivalDate;
    /**
     * 行程说明
     */
    private String tripDescription;
    /**
     * 版本号
     */
    private Integer version;
}