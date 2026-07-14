package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 补助汇总实体
 * 对应数据库表 t_subsidy
 */
@Data
@TableName("t_subsidy")
public class Subsidy {

    @TableId(type = IdType.AUTO)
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
    private LocalDate departureDate;

    /** 到达日期 */
    private LocalDate arrivalDate;

    /** 补助天数 */
    private Integer subsidyDays;

    /** 行程路线 */
    private String tripRoute;

    /** 补助城市 */
    private String subsidyCity;

    /** 城市类型：1-一线城市，2-二线城市，3-三线城市 */
    private Integer cityType;

    /** 申请金额 */
    private BigDecimal applyAmount;

    /** 补助金额 */
    private BigDecimal subsidyAmount;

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
