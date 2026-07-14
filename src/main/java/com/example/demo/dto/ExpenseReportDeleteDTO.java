package com.example.demo.dto;

/**
 * 单据删除入参
 *
 * @author system
 */
public class ExpenseReportDeleteDTO {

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