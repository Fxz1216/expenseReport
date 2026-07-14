package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.*;
import com.example.demo.service.ExpenseReportService;
import com.example.demo.vo.ExpenseReportDetailVO;
import com.example.demo.vo.ExpenseReportSaveVO;
import com.example.demo.dto.ExpenseReportWithdrawDTO;
import com.example.demo.dto.ExpenseReportSubmitDTO;
import com.example.demo.dto.ExpenseReportDeleteDTO;
import com.example.demo.dto.ExpenseReportUpdateDTO;
import com.example.demo.dto.ExpenseReportQueryDTO;
import com.example.demo.dto.ExpenseReportSaveDTO;
import com.example.demo.vo.PageVO;
import com.example.demo.dto.ExpenseReportInvalidateDTO;
import com.example.demo.vo.ExpenseReportVO;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/travel/report")
public class ExpenseReportController {

    @Resource
    private ExpenseReportService expenseReportService;

    /**
     * 报销单列表分页查询
     * POST /api/travel/report/list
     */
    @PostMapping("/list")
    public Result<PageVO<ExpenseReportVO>> getReportList(@RequestBody ExpenseReportQueryDTO query) {
        PageVO<ExpenseReportVO> data = expenseReportService.getReportList(query);
        return Result.success(data);
    }

    /**
     * 新建保存报销单（草稿）
     * POST /api/travel/report/save
     *
     * 业务规则：
     * 1. 校验title、reporterId、departmentId、companyId、businessTypeId非空
     * 2. 校验reporterId、departmentId、companyId、businessTypeId对应记录存在
     * 3. 自动生成报销单号（BX + YYYYMMDD + 4位序号）
     * 4. 报销单状态默认为 DRAFT（草稿）
     * 5. 乐观锁版本号从0开始
     * 6. 同时保存行程列表和补助日历列表
     */
    @PostMapping("/save")
    public Result<ExpenseReportSaveVO> saveReport(@RequestBody ExpenseReportSaveDTO dto) {
        try {
            ExpenseReportSaveVO vo = expenseReportService.saveReport(dto);
            return Result.success(vo);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /**
     * 编辑保存报销单（仅未提交状态可编辑）
     * POST /api/travel/report/update
     *
     * 业务规则：
     * 1. 校验报销单存在且状态为未提交（status=1）
     * 2. 校验乐观锁版本号匹配
     * 3. 校验必填字段
     * 4. 校验关联数据存在性
     * 5. 删除原行程、原补助、原补助日历（逻辑删除）
     * 6. 重新插入行程、补助、补助日历
     * 7. 更新报销单主表信息，版本号+1
     */
    @PostMapping("/update")
    public Result<ExpenseReportSaveVO> updateReport(@RequestBody ExpenseReportUpdateDTO dto) {
        try {
            ExpenseReportSaveVO vo = expenseReportService.updateReport(dto);
            return Result.success(vo);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }
    /**
     * 报销单详情查询
     * GET /api/travel/report/detail?id={id}
     *
     * 返回报销单完整详情，包括：
     * - 报销单主表信息
     * - 行程列表
     * - 补助信息列表
     * - 补助日历列表
     * - 费用合计（补助总金额、餐费/交通/通讯补助）
     */
    @GetMapping("/detail")
    public Result<ExpenseReportDetailVO> getReportDetail(@RequestParam Long id) {
        try {
            ExpenseReportDetailVO detail = expenseReportService.getReportDetail(id);
            return Result.success(detail);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }
    /**
     * 单据提交（未提交→审批中）
     * POST /api/travel/report/submit
     *
     * 业务规则：
     * 1. 校验报销单存在且状态为未提交（status=1）
     * 2. 校验乐观锁版本号匹配
     * 3. 后端执行金额核算校验
     * 4. 金额核算一致则更新状态为审批中，版本号+1
     * 5. 金额核算不一致则返回 400 错误
     */
    @PostMapping("/submit")
    public Result<Void> submitReport(@RequestBody ExpenseReportSubmitDTO dto) {
        try {
            expenseReportService.submitReport(dto);
            return Result.success("提交成功", null);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /**
     * 撤回审批中的报销单（POST /api/travel/report/withdraw）
     * <p>
     * 将审批中（status=2）的报销单撤回到未提交（status=1）状态
     * </p>
     *
     * @param dto 撤回数据（id、version）
     * @return 操作结果
     */
    @PostMapping("/withdraw")
    public Result<Void> withdrawReport(@RequestBody ExpenseReportWithdrawDTO dto) {
        try {
            expenseReportService.withdrawReport(dto);
            return Result.success("撤回成功", null);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }
    /**
     * 单据作废（未提交或审批通过→已作废）
     * POST /api/travel/report/invalidate
     *
     * 业务规则：
     * 1. 校验报销单存在且状态为未提交（status=1）或审批通过（status=3）
     * 2. 校验乐观锁版本号匹配
     * 3. 更新报销单状态为已作废（status=5），版本号+1
     * 4. 作废后不可恢复
     */
    @PostMapping("/invalidate")
    public Result<Void> invalidateReport(@RequestBody ExpenseReportInvalidateDTO dto) {
        try {
            expenseReportService.invalidateReport(dto);
            return Result.success("作废成功", null);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }
    /**
     * 单据删除（仅未提交状态可删除），级联逻辑删除关联数据
     * POST /api/travel/report/delete
     *
     * 业务规则：
     * 1. 校验报销单存在且状态为未提交（status=1）
     * 2. 校验乐观锁版本号匹配
     * 3. 逻辑删除报销单主表（deleted=1），版本号+1
     * 4. 逻辑删除关联的行程、补助、补助日历
     * 5. 删除后不可恢复
     */
    @PostMapping("/delete")
    public Result<Void> deleteReport(@RequestBody ExpenseReportDeleteDTO dto) {
        try {
            expenseReportService.deleteReport(dto);
            return Result.success("删除成功", null);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }
}
