package com.example.demo.dto;

import lombok.Data;

/**
 * 行程编辑请求参数
 * 对应接口 3.2 TRIP_UPDATE
 */
@Data
public class TripUpdateDTO {

    /** 报销单ID */
    private Long reportId;

    /** 版本号（报销单乐观锁） */
    private Integer version;

    /** 行程ID（文档兼容字段，与tripId等价） */
    private Long id;

    /** 行程ID */
    private Long tripId;

    /** 行程版本号（乐观锁） */
    private Integer tripVersion;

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
