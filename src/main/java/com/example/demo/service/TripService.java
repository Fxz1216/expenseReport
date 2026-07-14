package com.example.demo.service;

import com.example.demo.dto.TripAddDTO;
import com.example.demo.dto.TripCopyDataDTO;
import com.example.demo.dto.TripDeleteDTO;
import com.example.demo.dto.TripSaveDTO;
import com.example.demo.dto.TripUpdateDTO;
import com.example.demo.vo.TripAddResultVO;
import com.example.demo.vo.TripCopyDataVO;
import com.example.demo.vo.TripDetailVO;

import java.util.List;

/**
 * 行程业务接口
 */
public interface TripService {

    /**
     * 行程查询 - 根据报销单ID查询行程列表
     */
    List<TripDetailVO> listTripsByReportId(Long reportId);

    /**
     * 行程查询 - 根据行程ID查询行程详情
     */
    TripDetailVO getTripById(Long tripId);

    /**
     * 行程新增 - 在已有报销单上新增行程
     */
    TripDetailVO addTrip(Long reportId, TripSaveDTO dto);

    /**
     * 行程删除 - 在未提交状态下删除单个行程
     */
    void deleteTrip(Long reportId, Long tripId);

    /**
     * 行程新增（对应接口 3.1 TRIP_ADD）
     * 自动生成补助信息及补助日历
     */
    TripAddResultVO tripAdd(TripAddDTO dto);

    /**
     * 行程编辑（对应接口 3.2 TRIP_UPDATE）
     * 编辑已有行程，自动重新生成补助信息及补助日历
     */
    TripAddResultVO tripUpdate(TripUpdateDTO dto);

    /**
     * 行程删除（对应接口 3.3 TRIP_DELETE）
     * 级联逻辑删除关联的补助和补助日历，返回更新后的费用合计
     */
    TripAddResultVO tripDelete(TripDeleteDTO dto);

    /**
     * 行程复制数据（对应接口 3.4 TRIP_COPY_DATA）
     */
    TripCopyDataVO tripCopyData(TripCopyDataDTO dto);
}
