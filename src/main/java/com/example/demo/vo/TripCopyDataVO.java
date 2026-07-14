package com.example.demo.vo;

import lombok.Data;

/**
 * 行程复制数据出参
 * 对应接口 3.4 TRIP_COPY_DATA
 * 仅返回结构数据（不含日期），用于前端回填表单
 */
@Data
public class TripCopyDataVO {

    /** 出行人ID */
    private Long travelerId;

    /** 出行人姓名 */
    private String travelerName;

    /** 出发城市ID */
    private Long departureCityId;

    /** 出发城市名称 */
    private String departureCityName;

    /** 到达城市ID */
    private Long arrivalCityId;

    /** 到达城市名称 */
    private String arrivalCityName;

    /** 行程说明 */
    private String tripDescription;
}
