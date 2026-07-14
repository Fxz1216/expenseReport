package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.service.SubsidyService;
import com.example.demo.vo.SubsidyCalendarDetailVO;
import com.example.demo.vo.SubsidyDetailVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 补助管理控制器
 * 对应接口 SUBSIDY_CALENDAR_LIST, SUBSIDY_LIST
 */
@RestController
@RequestMapping("/api/travel/subsidy")
public class SubsidyController {

    @Resource
    private SubsidyService subsidyService;

    /**
     * 补助日历明细列表查询（4.1 SUBSIDY_CALENDAR_LIST）
     * GET /api/travel/subsidy/calendar/list?tripId=xxx
     *
     * 根据行程ID查询补助日历明细。
     */
    @GetMapping("/calendar/list")
    public Result<List<SubsidyCalendarDetailVO>> calendarList(@RequestParam Long tripId) {
        try {
            List<SubsidyCalendarDetailVO> result = subsidyService.getCalendarListByTripId(tripId);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /**
     * 补助列表查询（3.6 SUBSIDY_LIST）
     * GET /api/travel/subsidy/list?reportId=xxx
     *
     * 根据报销单ID查询补助列表（含日历明细）。
     */
    @GetMapping("/list")
    public Result<List<SubsidyDetailVO>> list(@RequestParam Long reportId) {
        try {
            List<SubsidyDetailVO> result = subsidyService.listSubsidiesByReportId(reportId);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }
}
