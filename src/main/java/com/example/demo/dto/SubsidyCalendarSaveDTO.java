package com.example.demo.dto;

import lombok.Data;

import com.example.demo.vo.SubsidyCalendarDetailVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 补助日历保存DTO
 * 用于补助日历批量保存接口（3.5 SUBSIDY_CALENDAR_SAVE），
 * 也作为 saveReport / updateReport / submitReport 中 subsidyCalendarList 的列表元素。
 */
@Data
public class SubsidyCalendarSaveDTO {
    /** 报销单ID（顶层字段） */
    private Long reportId;
    /** 补助ID（顶层字段） */
    private Long subsidyId;
    /** 版本号（顶层字段） */
    private Integer version;
    /** 日历明细列表（用于批量保存接口传出） */
    private List<SubsidyCalendarDetailVO> calendarList;

    // ========== 单个日历项字段（用于 save/update/submit 的列表元素） ==========
    /** 所属行程ID（前端传入的行程索引，service内部转换为DB tripId） */
    private Long tripId;
    /** 日历日期 */
    private String calendarDate;
    /** 餐费选中 */
    private Boolean mealSelected;
    /** 餐费金额 */
    private BigDecimal mealAmount;
    /** 交通选中 */
    private Boolean transportSelected;
    /** 交通金额 */
    private BigDecimal transportAmount;
    /** 通讯选中 */
    private Boolean communicationSelected;
    /** 通讯金额 */
    private BigDecimal communicationAmount;
}
