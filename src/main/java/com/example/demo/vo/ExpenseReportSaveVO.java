package com.example.demo.vo;

import lombok.Data;

/**
 * 报销单保存返回结果
 * 用于新建保存和编辑保存接口的统一返回
 */
@Data
public class ExpenseReportSaveVO {
    /** 报销单ID */
    private Long id;
    /** 报销单号 */
    private String reportNo;
    /** 乐观锁版本号 */
    private Integer version;
}
