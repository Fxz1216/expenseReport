package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.dto.SubsidyCalendarSaveDTO;
import com.example.demo.entity.ExpenseReport;
import com.example.demo.entity.Subsidy;
import com.example.demo.entity.SubsidyCalendar;
import com.example.demo.entity.Trip;
import com.example.demo.mapper.ExpenseReportMapper;
import com.example.demo.mapper.SubsidyCalendarMapper;
import com.example.demo.mapper.SubsidyMapper;
import com.example.demo.mapper.TripMapper;
import com.example.demo.service.SubsidyService;
import com.example.demo.vo.SubsidyCalendarDetailVO;
import com.example.demo.vo.SubsidyDetailVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 补助业务实现
 * 对应接口 3.5 SUBSIDY_CALENDAR_LIST, 3.6 SUBSIDY_LIST, 3.7 SUBSIDY_SAVE
 */
@Service
public class SubsidyServiceImpl implements SubsidyService {

    private static final int STATUS_DRAFT = 1;

    @Resource
    private SubsidyMapper subsidyMapper;
    @Resource
    private SubsidyCalendarMapper subsidyCalendarMapper;
    @Resource
    private ExpenseReportMapper expenseReportMapper;
    @Resource
    private TripMapper tripMapper;

    @Override
    public SubsidyDetailVO getSubsidyDetail(Long reportId, Long subsidyId) {
        Subsidy subsidy = subsidyMapper.selectById(subsidyId);
        if (subsidy == null) {
            throw new RuntimeException("补助记录不存在，subsidyId=" + subsidyId);
        }
        SubsidyDetailVO vo = new SubsidyDetailVO();
        vo.setId(subsidy.getId());
        vo.setReportId(subsidy.getReportId());
        vo.setTripId(subsidy.getTripId());
        vo.setTravelerId(subsidy.getTravelerId());
        vo.setTravelerName(subsidy.getTravelerName());
        vo.setDepartureDate(subsidy.getDepartureDate() != null ? subsidy.getDepartureDate().toString() : null);
        vo.setArrivalDate(subsidy.getArrivalDate() != null ? subsidy.getArrivalDate().toString() : null);
        vo.setSubsidyDays(subsidy.getSubsidyDays());
        vo.setTripRoute(subsidy.getTripRoute());
        vo.setSubsidyCity(subsidy.getSubsidyCity());
        vo.setCityType(subsidy.getCityType());
        vo.setApplyAmount(subsidy.getApplyAmount());
        vo.setSubsidyAmount(subsidy.getSubsidyAmount());
        vo.setVersion(subsidy.getVersion());
        return vo;
    }

    @Override
    public List<SubsidyCalendarDetailVO> getCalendarList(Long reportId, Long subsidyId) {
        LambdaQueryWrapper<SubsidyCalendar> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SubsidyCalendar::getSubsidyId, subsidyId);
        wrapper.eq(SubsidyCalendar::getReportId, reportId);
        wrapper.eq(SubsidyCalendar::getDeleted, 0);
        wrapper.orderByAsc(SubsidyCalendar::getCalendarDate);
        List<SubsidyCalendar> calendars = subsidyCalendarMapper.selectList(wrapper);
        List<SubsidyCalendarDetailVO> result = new ArrayList<>();
        if (calendars != null) {
            for (SubsidyCalendar cal : calendars) {
                SubsidyCalendarDetailVO vo = new SubsidyCalendarDetailVO();
                vo.setId(cal.getId());
                vo.setSubsidyId(cal.getSubsidyId());
                vo.setReportId(cal.getReportId());
                vo.setCalendarDate(cal.getCalendarDate() != null ? cal.getCalendarDate().toString() : null);
                vo.setWeekDay(cal.getWeekDay());
                vo.setMealSelected(cal.getMealSelected() != null && cal.getMealSelected() == 1);
                vo.setMealStandard(cal.getMealStandard());
                vo.setMealAmount(cal.getMealAmount());
                vo.setTransportSelected(cal.getTransportSelected() != null && cal.getTransportSelected() == 1);
                vo.setTransportStandard(cal.getTransportStandard());
                vo.setTransportAmount(cal.getTransportAmount());
                vo.setCommunicationSelected(cal.getCommunicationSelected() != null && cal.getCommunicationSelected() == 1);
                vo.setCommunicationStandard(cal.getCommunicationStandard());
                vo.setCommunicationAmount(cal.getCommunicationAmount());
                vo.setVersion(cal.getVersion());
                result.add(vo);
            }
        }
        return result;
    }

    @Override
    public List<SubsidyCalendarDetailVO> getCalendarListByTripId(Long tripId) {
        // 根据行程ID查询关联的补助
        LambdaQueryWrapper<Subsidy> subsidyWrapper = new LambdaQueryWrapper<>();
        subsidyWrapper.eq(Subsidy::getTripId, tripId);
        subsidyWrapper.eq(Subsidy::getDeleted, 0);
        Subsidy subsidy = subsidyMapper.selectOne(subsidyWrapper);
        if (subsidy == null) {
            throw new RuntimeException("未找到对应行程的补助记录，tripId=" + tripId);
        }
        return getCalendarList(subsidy.getReportId(), subsidy.getId());
    }

    @Override
    public List<SubsidyDetailVO> listSubsidiesByReportId(Long reportId) {
        LambdaQueryWrapper<Subsidy> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Subsidy::getReportId, reportId);
        wrapper.eq(Subsidy::getDeleted, 0);
        wrapper.orderByAsc(Subsidy::getId);
        List<Subsidy> subsidies = subsidyMapper.selectList(wrapper);
        List<SubsidyDetailVO> result = new ArrayList<>();
        if (subsidies != null) {
            for (Subsidy subsidy : subsidies) {
                SubsidyDetailVO vo = new SubsidyDetailVO();
                vo.setId(subsidy.getId());
                vo.setReportId(subsidy.getReportId());
                vo.setTripId(subsidy.getTripId());
                vo.setTravelerId(subsidy.getTravelerId());
                vo.setTravelerName(subsidy.getTravelerName());
                vo.setDepartureDate(subsidy.getDepartureDate() != null ? subsidy.getDepartureDate().toString() : null);
                vo.setArrivalDate(subsidy.getArrivalDate() != null ? subsidy.getArrivalDate().toString() : null);
                vo.setSubsidyDays(subsidy.getSubsidyDays());
                vo.setTripRoute(subsidy.getTripRoute());
                vo.setSubsidyCity(subsidy.getSubsidyCity());
                vo.setCityType(subsidy.getCityType());
                vo.setApplyAmount(subsidy.getApplyAmount());
                vo.setSubsidyAmount(subsidy.getSubsidyAmount());
                vo.setVersion(subsidy.getVersion());
                List<SubsidyCalendarDetailVO> calendarList = getCalendarList(reportId, subsidy.getId());
                vo.setCalendarList(calendarList);
                // 从日历明细汇总分类金额
                BigDecimal mealAmount = BigDecimal.ZERO;
                BigDecimal transportAmount = BigDecimal.ZERO;
                BigDecimal communicationAmount = BigDecimal.ZERO;
                if (calendarList != null) {
                    for (SubsidyCalendarDetailVO cal : calendarList) {
                        if (Boolean.TRUE.equals(cal.getMealSelected()) && cal.getMealAmount() != null) {
                            mealAmount = mealAmount.add(cal.getMealAmount());
                        }
                        if (Boolean.TRUE.equals(cal.getTransportSelected()) && cal.getTransportAmount() != null) {
                            transportAmount = transportAmount.add(cal.getTransportAmount());
                        }
                        if (Boolean.TRUE.equals(cal.getCommunicationSelected()) && cal.getCommunicationAmount() != null) {
                            communicationAmount = communicationAmount.add(cal.getCommunicationAmount());
                        }
                    }
                }
                vo.setMealAmount(mealAmount);
                vo.setTransportAmount(transportAmount);
                vo.setCommunicationAmount(communicationAmount);
                result.add(vo);
            }
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveCalendar(SubsidyCalendarSaveDTO dto) {
        if (dto.getReportId() == null) {
            throw new RuntimeException("报销单ID不能为空");
        }
        if (dto.getSubsidyId() == null) {
            throw new RuntimeException("补助ID不能为空");
        }
        if (dto.getVersion() == null) {
            throw new RuntimeException("版本号不能为空");
        }
        if (dto.getCalendarList() == null || dto.getCalendarList().isEmpty()) {
            throw new RuntimeException("补助日历数据不能为空");
        }

        // 校验报销单
        ExpenseReport report = expenseReportMapper.selectById(dto.getReportId());
        if (report == null) {
            throw new RuntimeException("报销单不存在，id=" + dto.getReportId());
        }
        if (report.getStatus() != STATUS_DRAFT) {
            throw new RuntimeException("当前单据状态不允许操作，仅未提交状态可操作");
        }
        if (!report.getVersion().equals(dto.getVersion())) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }

        // 校验补助存在
        Subsidy subsidy = subsidyMapper.selectById(dto.getSubsidyId());
        if (subsidy == null) {
            throw new RuntimeException("补助记录不存在，subsidyId=" + dto.getSubsidyId());
        }

        BigDecimal totalSubsidy = BigDecimal.ZERO;
        BigDecimal totalMeal = BigDecimal.ZERO;
        BigDecimal totalTransport = BigDecimal.ZERO;
        BigDecimal totalCommunication = BigDecimal.ZERO;

        for (SubsidyCalendarDetailVO item : dto.getCalendarList()) {
            // 查询或新增日历项
            SubsidyCalendar calendar;
            if (item.getId() != null && item.getId() > 0) {
                calendar = subsidyCalendarMapper.selectById(item.getId());
                if (calendar == null) {
                    throw new RuntimeException("日历明细不存在，id=" + item.getId());
                }
                calendar.setMealSelected(Boolean.TRUE.equals(item.getMealSelected()) ? 1 : 0);
                calendar.setMealStandard(item.getMealStandard() != null ? item.getMealStandard() : BigDecimal.ZERO);
                calendar.setMealAmount(item.getMealAmount() != null ? item.getMealAmount() : BigDecimal.ZERO);
                calendar.setTransportSelected(Boolean.TRUE.equals(item.getTransportSelected()) ? 1 : 0);
                calendar.setTransportStandard(item.getTransportStandard() != null ? item.getTransportStandard() : BigDecimal.ZERO);
                calendar.setTransportAmount(item.getTransportAmount() != null ? item.getTransportAmount() : BigDecimal.ZERO);
                calendar.setCommunicationSelected(Boolean.TRUE.equals(item.getCommunicationSelected()) ? 1 : 0);
                calendar.setCommunicationStandard(item.getCommunicationStandard() != null ? item.getCommunicationStandard() : BigDecimal.ZERO);
                calendar.setCommunicationAmount(item.getCommunicationAmount() != null ? item.getCommunicationAmount() : BigDecimal.ZERO);
                if (item.getVersion() != null) {
                    calendar.setVersion(item.getVersion());
                }
                calendar.setUpdateBy("system");
                subsidyCalendarMapper.updateById(calendar);
            } else {
                // 新增日历项（但通常日历项由行程新增时批量生成，此处作为补充）
                calendar = new SubsidyCalendar();
                calendar.setSubsidyId(dto.getSubsidyId());
                calendar.setReportId(dto.getReportId());
                calendar.setCalendarDate(LocalDate.parse(item.getCalendarDate()));
                calendar.setWeekDay(item.getWeekDay());
                calendar.setMealSelected(Boolean.TRUE.equals(item.getMealSelected()) ? 1 : 0);
                calendar.setMealStandard(item.getMealStandard() != null ? item.getMealStandard() : BigDecimal.ZERO);
                calendar.setMealAmount(item.getMealAmount() != null ? item.getMealAmount() : BigDecimal.ZERO);
                calendar.setTransportSelected(Boolean.TRUE.equals(item.getTransportSelected()) ? 1 : 0);
                calendar.setTransportStandard(item.getTransportStandard() != null ? item.getTransportStandard() : BigDecimal.ZERO);
                calendar.setTransportAmount(item.getTransportAmount() != null ? item.getTransportAmount() : BigDecimal.ZERO);
                calendar.setCommunicationSelected(Boolean.TRUE.equals(item.getCommunicationSelected()) ? 1 : 0);
                calendar.setCommunicationStandard(item.getCommunicationStandard() != null ? item.getCommunicationStandard() : BigDecimal.ZERO);
                calendar.setCommunicationAmount(item.getCommunicationAmount() != null ? item.getCommunicationAmount() : BigDecimal.ZERO);
                calendar.setVersion(0);
                calendar.setDeleted(0);
                calendar.setCreateBy("system");
                subsidyCalendarMapper.insert(calendar);
            }

            // 汇总金额
            if (Boolean.TRUE.equals(item.getMealSelected()) && item.getMealAmount() != null) {
                totalMeal = totalMeal.add(item.getMealAmount());
            }
            if (Boolean.TRUE.equals(item.getTransportSelected()) && item.getTransportAmount() != null) {
                totalTransport = totalTransport.add(item.getTransportAmount());
            }
            if (Boolean.TRUE.equals(item.getCommunicationSelected()) && item.getCommunicationAmount() != null) {
                totalCommunication = totalCommunication.add(item.getCommunicationAmount());
            }
        }

        // 更新补助汇总信息（申请金额 = 补助金额）
        BigDecimal totalAmount = totalMeal.add(totalTransport).add(totalCommunication);
        Subsidy updateSubsidy = new Subsidy();
        updateSubsidy.setId(dto.getSubsidyId());
        updateSubsidy.setApplyAmount(totalAmount);
        updateSubsidy.setSubsidyAmount(totalAmount);
        updateSubsidy.setVersion(dto.getVersion());
        updateSubsidy.setUpdateBy("system");
        subsidyMapper.updateById(updateSubsidy);
    }
}
