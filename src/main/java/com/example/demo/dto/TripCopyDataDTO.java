package com.example.demo.dto;

import lombok.Data;

/**
 * 行程复制数据请求参数
 * 对应接口 3.4 TRIP_COPY_DATA
 */
@Data
public class TripCopyDataDTO {

    /** 源行程ID */
    private Long id;
}
