package com.example.demo.dto;

import lombok.Data;

/**
 * 行程保存请求参数
 * 用于报销单新建/编辑保存时携带的行程数据，
 * 以及行程管理接口（A.3.1 行程新增、A.3.2 行程编辑）的请求参数
 */
@Data
public class TripSaveDTO {
    /** 行程ID（前端传入，用于关联补助日历） */
    private Long tripId;
    /** 出行人ID（必填，数据来源：员工数据表） */
    private Long travelerId;
    /** 出发城市ID（必填，数据来源：城市数据表） */
    private Long departureCityId;
    /** 到达城市ID（必填，不能与出发城市相同） */
    private Long arrivalCityId;
    /** 出发日期（必填，格式 yyyy-MM-dd，不晚于到达日期） */
    private String departureDate;
    /** 到达日期（必填，格式 yyyy-MM-dd，不早于出发日期） */
    private String arrivalDate;
    /** 行程说明（可选，最大500字符） */
    private String tripDescription;
}
