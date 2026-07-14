package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_expense_report")
public class ExpenseReport {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String reportNo;
    private String title;
    private String travelReason;
    private Long reporterId;
    private String reporterName;
    private Long departmentId;
    private String departmentName;
    private Long companyId;
    private String companyName;
    private Long businessTypeId;
    private String businessTypeName;
    private BigDecimal totalSubsidyAmount;
    private BigDecimal mealSubsidyAmount;
    private BigDecimal transportSubsidyAmount;
    private BigDecimal communicationSubsidyAmount;
    private String remark;
    private Integer status;
    @Version
    private Integer version;
    private String createBy;
    private LocalDateTime createTime;
    private String updateBy;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
