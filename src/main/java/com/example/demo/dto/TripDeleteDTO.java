package com.example.demo.dto;

import lombok.Data;

/**
 * 行程删除请求参数
 * 对应接口 3.3 TRIP_DELETE
 */
@Data
public class TripDeleteDTO {

    /** 报销单ID */
    private Long reportId;

    /** 版本号（报销单乐观锁） */
    private Integer version;

    /** 行程ID（文档兼容字段，与tripId等价） */
    private Long id;

    /** 行程ID */
    private Long tripId;
}
