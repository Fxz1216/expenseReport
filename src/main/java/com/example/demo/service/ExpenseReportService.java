package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.vo.ExpenseReportSaveVO;
import com.example.demo.vo.ExpenseReportVO;
import com.example.demo.vo.ExpenseReportDetailVO;
import com.example.demo.dto.ExpenseReportDeleteDTO;
import com.example.demo.vo.PageVO;

public interface ExpenseReportService {

    /**
     * 多条件组合查询报销单列表（分页）
     * @param query 查询条件
     * @return 分页结果（包含总记录数和当前页数据列表）
     */
    PageVO<ExpenseReportVO> getReportList(ExpenseReportQueryDTO query);

    /**
     * 新建保存报销单（草稿）
     * <p>
     * 业务规则：
     * 1. 校验title、reporterId、departmentId、companyId、businessTypeId非空
     * 2. 校验reporterId、departmentId、companyId、businessTypeId对应记录存在
     * 3. 自动生成报销单号（BX + YYYYMMDD + 4位序号），例如 BX202605150001
     * 4. 报销单状态默认为 DRAFT（草稿）
     * 5. 乐观锁版本号从0开始
     * 6. 同时保存行程列表和补助日历列表
     * </p>
     *
     * @param dto 报销单保存数据
     * @return 保存结果（id、reportNo、version）
     * @throws RuntimeException 校验失败或保存失败时抛出异常
     */
    ExpenseReportSaveVO saveReport(ExpenseReportSaveDTO dto);
    /**
     * 查询报销单详情（含行程、补助、补助日历）
     * <p>
     * 根据报销单ID查询完整详情，包括：
     * - 报销单主表信息
     * - 行程列表
     * - 补助信息列表
     * - 补助日历列表
     * - 费用合计（补助总金额、餐费/交通/通讯补助）
     * </p>
     *
     * @param reportId 报销单ID
     * @return 报销单完整详情
     * @throws RuntimeException 报销单不存在时抛出异常
     */
    ExpenseReportDetailVO getReportDetail(Long reportId);

    /**
     * 编辑保存报销单（仅未提交状态可编辑）
     * <p>
     * 业务规则：
     * 1. 校验报销单存在且状态为未提交（status=1）
     * 2. 校验乐观锁版本号匹配
     * 3. 校验必填字段
     * 4. 校验关联数据存在性
     * 5. 删除原行程、原补助、原补助日历（逻辑删除）
     * 6. 重新插入行程、补助、补助日历
     * 7. 更新报销单主表信息，版本号+1
     * </p>
     *
     * @param dto 报销单编辑数据
     * @return 保存结果（id、reportNo、新version）
     * @throws RuntimeException 校验失败或保存失败时抛出异常
     */
    ExpenseReportSaveVO updateReport(ExpenseReportUpdateDTO dto);
    /**
     * 提交报销单（未提交→审批中），后端执行金额核算校验
     * <p>
     * 业务规则：
     * 1. 校验报销单存在且状态为未提交（status=1）
     * 2. 校验乐观锁版本号匹配
     * 3. 后端重新计算补助金额，与前端提交数据做核算校验
     * 4. 金额核算一致则更新状态为审批中，版本号+1
     * 5. 金额核算不一致则返回错误提示
     * </p>
     *
     * @param dto 提交数据（id、version、subsidyCalendarList）
     * @throws RuntimeException 校验失败或核算不一致时抛出异常
     */
    void submitReport(ExpenseReportSubmitDTO dto);
    /**
     * 撤回审批中的报销单（审批中→未提交）
     * <p>
     * 业务规则：
     * 1. 校验报销单存在且状态为审批中（status=2）
     * 2. 校验乐观锁版本号匹配
     * 3. 更新报销单状态为未提交（status=1），版本号+1
     * 4. 调用审批系统Feign接口取消审批（预留，当前仅抛模拟异常以提醒接入）
     * </p>
     *
     * @param dto 撤回数据（id、version）
     * @throws RuntimeException 校验失败或状态不允许时抛出异常
     */
    void withdrawReport(ExpenseReportWithdrawDTO dto);

    /**
     * 作废单据（未提交或审批通过→已作废）
     * <p>
     * 业务规则：
     * 1. 校验报销单存在且状态为未提交（status=1）或审批通过（status=3）
     * 2. 校验乐观锁版本号匹配
     * 3. 更新报销单状态为已作废（status=5），版本号+1
     * 4. 作废后不可恢复
     * </p>
     *
     * @param dto 作废数据（id、version）
     * @throws RuntimeException 校验失败或状态不允许时抛出异常
     */
    void invalidateReport(ExpenseReportInvalidateDTO dto);
    /**
     * 删除报销单（仅未提交状态可删除），级联逻辑删除关联数据
     * <p>
     * 业务规则：
     * 1. 校验报销单存在且状态为未提交（status=1）
     * 2. 校验乐观锁版本号匹配
     * 3. 逻辑删除报销单主表（deleted=1），版本号+1
     * 4. 逻辑删除关联的行程、补助、补助日历
     * 5. 删除后不可恢复
     * </p>
     *
     * @param dto 删除数据（id、version）
     * @throws RuntimeException 校验失败或状态不允许时抛出异常
     */
    void deleteReport(ExpenseReportDeleteDTO dto);
}
