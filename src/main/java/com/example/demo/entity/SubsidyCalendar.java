package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 补助日历明细实体
 * 对应数据库表 t_subsidy_calendar
 */
@Data
@TableName("t_subsidy_calendar")
public class SubsidyCalendar {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 补助ID */
    private Long subsidyId;

    /** 报销单ID */
    private Long reportId;

    /** 日历日期 */
    private LocalDate calendarDate;

    /** 星期几（1=周一，7=周日） */
    private Integer weekDay;

    /** 餐补是否选中（0=否，1=是） */
    private Integer mealSelected;

    /** 餐补标准金额 */
    private BigDecimal mealStandard;

    /** 餐补金额 */
    private BigDecimal mealAmount;

    /** 交通补助是否选中（0=否，1=是） */
    private Integer transportSelected;

    /** 交通补助标准金额 */
    private BigDecimal transportStandard;

    /** 交通补助金额 */
    private BigDecimal transportAmount;

    /** 通讯补助是否选中（0=否，1=是） */
    private Integer communicationSelected;

    /** 通讯补助标准金额 */
    private BigDecimal communicationStandard;

    /** 通讯补助金额 */
    private BigDecimal communicationAmount;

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
