package com.example.demo.service;

/**
 * 报销单号生成服务
 * 单号格式：BX + YYYYMMDD + 4位序号，例如 BX202605150001
 */
public interface ReportNoService {

    /**
     * 生成报销单号
     * @return 报销单号，如 BX202605150001
     */
    String generateReportNo();
}
