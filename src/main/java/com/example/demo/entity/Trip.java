package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 行程实体
 * 对应数据库表 t_trip
 */
@Data
@TableName("t_trip")
public class Trip {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 报销单ID */
    private Long reportId;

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

    /** 出发日期 */
    private LocalDate departureDate;

    /** 到达日期 */
    private LocalDate arrivalDate;

    /** 行程说明 */
    private String tripDescription;

    /** 乐观锁版本号 */
    @Version
    private Integer version;

    /** 逻辑删除标记（0=未删除，1=已删除） */
    @TableLogic
    private Integer deleted;

    /** 创建人 */
    private String createBy;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新人 */
    private String updateBy;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
