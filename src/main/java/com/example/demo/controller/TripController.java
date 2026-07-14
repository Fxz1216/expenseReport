package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.TripAddDTO;
import com.example.demo.dto.TripCopyDataDTO;
import com.example.demo.dto.TripDeleteDTO;
import com.example.demo.dto.TripUpdateDTO;
import com.example.demo.service.TripService;
import com.example.demo.vo.TripAddResultVO;
import com.example.demo.vo.TripCopyDataVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 行程管理控制器
 * 对应接口 3.1 TRIP_ADD, 3.2 TRIP_UPDATE, 3.3 TRIP_DELETE, 3.4 TRIP_COPY_DATA
 */
@RestController
@RequestMapping("/api/travel/trip")
public class TripController {

    @Resource
    private TripService tripService;

    /**
     * 行程新增（3.1 TRIP_ADD）
     * POST /api/travel/trip/add
     *
     * 在已有报销单上新增行程，自动生成补助信息及补助日历。
     */
    @PostMapping("/add")
    public Result<TripAddResultVO> tripAdd(@RequestBody TripAddDTO dto) {
        try {
            TripAddResultVO result = tripService.tripAdd(dto);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /**
     * 行程编辑（3.2 TRIP_UPDATE）
     * POST /api/travel/trip/update
     *
     * 编辑已有行程，自动重新生成补助信息及补助日历。
     */
    @PostMapping("/update")
    public Result<TripAddResultVO> tripUpdate(@RequestBody TripUpdateDTO dto) {
        try {
            TripAddResultVO result = tripService.tripUpdate(dto);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /**
     * 行程删除（3.3 TRIP_DELETE）
     * POST /api/travel/trip/delete
     *
     * 删除报销单下的单个行程，级联逻辑删除关联的补助和补助日历。
     */
    @PostMapping("/delete")
    public Result<TripAddResultVO> tripDelete(@RequestBody TripDeleteDTO dto) {
        try {
            TripAddResultVO result = tripService.tripDelete(dto);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /**
     * 行程复制数据（3.4 TRIP_COPY_DATA）
     * POST /api/travel/trip/copyData
     *
     * 根据源行程ID返回结构数据（不含日期），用于前端回填表单。
     */
    @PostMapping("/copyData")
    public Result<TripCopyDataVO> tripCopyData(@RequestBody TripCopyDataDTO dto) {
        try {
            TripCopyDataVO result = tripService.tripCopyData(dto);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }
}
