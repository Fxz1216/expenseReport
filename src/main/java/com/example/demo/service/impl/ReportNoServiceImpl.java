package com.example.demo.service.impl;

import com.example.demo.mapper.ExpenseReportMapper;
import com.example.demo.service.ReportNoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 报销单号生成服务实现
 * 单号格式：BX + YYYYMMDD + 4位序号，例如 BX202605150001
 * 
 * 并发控制策略：
 * - 使用 ReentrantLock 按日期维度加锁，确保同一天内单号串行生成
 * - 最多重试3次防止极端并发场景
 * - 4位序号补零，支持单日最大9999个单号
 */
@Service
public class ReportNoServiceImpl implements ReportNoService {

    private static final Logger log = LoggerFactory.getLogger(ReportNoServiceImpl.class);

    private static final String PREFIX = "BX";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final int MAX_RETRY = 3;
    private static final int MAX_SEQ = 9999;

    /** 日期维度的锁，确保同一天的单号串行生成 */
    private final ReentrantLock lock = new ReentrantLock();

    private final ExpenseReportMapper expenseReportMapper;

    public ReportNoServiceImpl(ExpenseReportMapper expenseReportMapper) {
        this.expenseReportMapper = expenseReportMapper;
    }

    @Override
    public String generateReportNo() {
        int retryCount = 0;
        while (retryCount < MAX_RETRY) {
            try {
                // 加锁，按日期维度串行生成单号
                lock.lock();
                try {
                    return doGenerateReportNo();
                } finally {
                    lock.unlock();
                }
            } catch (Exception e) {
                retryCount++;
                log.warn("生成报销单号失败，第{}次重试", retryCount, e);
                if (retryCount >= MAX_RETRY) {
                    throw new RuntimeException("生成报销单号失败，已重试" + MAX_RETRY + "次", e);
                }
            }
        }
        throw new RuntimeException("生成报销单号失败，超过最大重试次数");
    }

    /**
     * 实际生成单号逻辑
     * 1. 获取当前日期，格式化为8位字符串
     * 2. 拼接日期前缀：BX + YYYYMMDD
     * 3. 查询当日已有的最大序号
     * 4. 序号 = 最大序号 + 1，补零到4位
     * 5. 拼接完整单号：BX + 日期 + 4位序号
     */
    private String doGenerateReportNo() {
        // 1. 获取当前日期
        LocalDate today = LocalDate.now();
        String dateStr = today.format(DATE_FORMATTER);

        // 2. 拼接日期前缀：BX20260515
        String datePrefix = PREFIX + dateStr;

        // 3. 查询当日最大序号
        Integer maxSeq = expenseReportMapper.selectMaxSeqByDatePrefix(datePrefix);
        int nextSeq = (maxSeq == null ? 0 : maxSeq) + 1;

        // 4. 校验序号上限
        if (nextSeq > MAX_SEQ) {
            throw new RuntimeException("当日报销单号已达到上限（" + MAX_SEQ + "），无法生成新单号");
        }

        // 5. 拼接完整单号：BX202605150001
        String reportNo = datePrefix + String.format("%04d", nextSeq);

        log.info("生成报销单号：{}", reportNo);
        return reportNo;
    }
}
