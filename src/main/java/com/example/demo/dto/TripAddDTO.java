package com.example.demo.dto;

import lombok.Data;

/**
 * 行程新增请求参数
 * 对应接口 3.1 TRIP_ADD
 */
@Data
public class TripAddDTO {

    /** 报销单ID */
    private Long reportId;

    /** 版本号（乐观锁） */
    private Integer version;

    /** 出行人ID */
    private Long travelerId;

    /** 出发城市ID */
    private Long departureCityId;

    /** 到达城市ID */
    private Long arrivalCityId;

    /** 出发日期 */
    private String departureDate;

    /** 到达日期 */
    private String arrivalDate;

    /** 行程说明 */
    private String tripDescription;
}
