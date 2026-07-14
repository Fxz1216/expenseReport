package com.example.demo.dto;

/**
 * 单据作废入参
 * <p>
 * 作废单据（未提交或审批通过状态），作废后不可恢复
 * </p>
 *
 * @author system
 */
public class ExpenseReportInvalidateDTO {

    /** 报销单ID */
    private Long id;

    /** 版本号（乐观锁） */
    private Integer version;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}