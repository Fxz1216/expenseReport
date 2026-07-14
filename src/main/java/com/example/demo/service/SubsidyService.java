package com.example.demo.service;

import com.example.demo.dto.SubsidyCalendarSaveDTO;
import com.example.demo.vo.SubsidyCalendarDetailVO;
import com.example.demo.vo.SubsidyDetailVO;

import java.util.List;

/**
 * 补助业务接口
 */
public interface SubsidyService {

    /**
     * 补助日历列表查询
     */
    List<SubsidyCalendarDetailVO> getCalendarList(Long reportId, Long subsidyId);

    /**
     * 根据行程ID查询补助日历列表
     */
    List<SubsidyCalendarDetailVO> getCalendarListByTripId(Long tripId);

    /**
     * 补助列表查询
     */
    List<SubsidyDetailVO> listSubsidiesByReportId(Long reportId);

    /**
     * 补助详情查询
     */
    SubsidyDetailVO getSubsidyDetail(Long reportId, Long subsidyId);

    /**
     * 补助日历保存
     */
    void saveCalendar(SubsidyCalendarSaveDTO dto);
}
