package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.demo.dto.TripAddDTO;
import com.example.demo.dto.TripCopyDataDTO;
import com.example.demo.dto.TripDeleteDTO;
import com.example.demo.dto.TripSaveDTO;
import com.example.demo.dto.TripUpdateDTO;
import com.example.demo.entity.*;
import com.example.demo.mapper.*;
import com.example.demo.service.TripService;
import com.example.demo.vo.SubsidyCalendarDetailVO;
import com.example.demo.vo.TripAddResultVO;
import com.example.demo.vo.TripCopyDataVO;
import com.example.demo.vo.TripDetailVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 行程业务实现
 * 对应接口 3.1 TRIP_ADD, 3.2 TRIP_UPDATE, 3.3 TRIP_DELETE, 3.4 TRIP_COPY_DATA
 */
@Service
public class TripServiceImpl implements TripService {

    /** 报销单状态：草稿 */
    private static final int STATUS_DRAFT = 1;

    /** 城市类型：1-一线城市，2-二线城市，3-三线城市 */
    private static final int CITY_TYPE_FIRST_TIER = 1;
    private static final int CITY_TYPE_SECOND_TIER = 2;
    private static final int CITY_TYPE_THIRD_TIER = 3;

    /** 餐费补助标准：一线100元/天，二线80元/天，三线50元/天 */
    private static final BigDecimal MEAL_STANDARD_FIRST = new BigDecimal("100.00");
    private static final BigDecimal MEAL_STANDARD_SECOND = new BigDecimal("80.00");
    private static final BigDecimal MEAL_STANDARD_THIRD = new BigDecimal("50.00");
    /** 交通补助标准：所有城市40元/天 */
    private static final BigDecimal TRANSPORT_STANDARD = new BigDecimal("40.00");
    /** 通讯补助标准：所有城市40元/天 */
    private static final BigDecimal COMMUNICATION_STANDARD = new BigDecimal("40.00");

    @Resource
    private ExpenseReportMapper expenseReportMapper;
    @Resource
    private TripMapper tripMapper;
    @Resource
    private SubsidyMapper subsidyMapper;
    @Resource
    private SubsidyCalendarMapper subsidyCalendarMapper;
    @Resource
    private EmployeeMapper employeeMapper;
    @Resource
    private CityMapper cityMapper;

    @Override
    public List<TripDetailVO> listTripsByReportId(Long reportId) {
        LambdaQueryWrapper<Trip> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Trip::getReportId, reportId);
        wrapper.eq(Trip::getDeleted, 0);
        List<Trip> trips = tripMapper.selectList(wrapper);
        List<TripDetailVO> result = new ArrayList<>();
        if (trips != null) {
            for (Trip trip : trips) {
                TripDetailVO vo = new TripDetailVO();
                vo.setId(trip.getId());
                vo.setTravelerId(trip.getTravelerId());
                vo.setTravelerName(trip.getTravelerName());
                vo.setDepartureCityId(trip.getDepartureCityId());
                vo.setDepartureCityName(trip.getDepartureCityName());
                vo.setArrivalCityId(trip.getArrivalCityId());
                vo.setArrivalCityName(trip.getArrivalCityName());
                vo.setDepartureDate(trip.getDepartureDate() != null ? trip.getDepartureDate().toString() : null);
                vo.setArrivalDate(trip.getArrivalDate() != null ? trip.getArrivalDate().toString() : null);
                vo.setTripDescription(trip.getTripDescription());
                vo.setVersion(trip.getVersion());
                result.add(vo);
            }
        }
        return result;
    }

    @Override
    public TripDetailVO getTripById(Long tripId) {
        Trip trip = tripMapper.selectById(tripId);
        if (trip == null) {
            throw new RuntimeException("行程不存在，tripId=" + tripId);
        }
        TripDetailVO vo = new TripDetailVO();
        vo.setId(trip.getId());
        vo.setTravelerId(trip.getTravelerId());
        vo.setTravelerName(trip.getTravelerName());
        vo.setDepartureCityId(trip.getDepartureCityId());
        vo.setDepartureCityName(trip.getDepartureCityName());
        vo.setArrivalCityId(trip.getArrivalCityId());
        vo.setArrivalCityName(trip.getArrivalCityName());
        vo.setDepartureDate(trip.getDepartureDate() != null ? trip.getDepartureDate().toString() : null);
        vo.setArrivalDate(trip.getArrivalDate() != null ? trip.getArrivalDate().toString() : null);
        vo.setTripDescription(trip.getTripDescription());
        vo.setVersion(trip.getVersion());
        return vo;
    }

    @Override
    public TripDetailVO addTrip(Long reportId, TripSaveDTO dto) {
        // 简化的 addTrip（用于报销单保存/编辑时的批量添加），此处保留旧接口兼容
        return null; // 实际由 ExpenseReportServiceImpl 中直接处理
    }

    @Override
    public void deleteTrip(Long reportId, Long tripId) {
        // 简化的 deleteTrip，此处保留旧接口兼容
    }

    /**
     * 行程新增（3.1 TRIP_ADD）
     * 独立接口：在已有报销单上新增单个行程，自动生成补助信息和日历
     */
    @Transactional(rollbackFor = Exception.class)
    public TripAddResultVO tripAdd(TripAddDTO dto) {
        // ==================== 1. 参数校验 ====================
        if (dto.getReportId() == null) {
            throw new RuntimeException("报销单ID不能为空");
        }
        if (dto.getVersion() == null) {
            throw new RuntimeException("版本号不能为空");
        }
        if (dto.getTravelerId() == null) {
            throw new RuntimeException("出行人不能为空");
        }
        if (dto.getDepartureCityId() == null) {
            throw new RuntimeException("出发城市不能为空");
        }
        if (dto.getArrivalCityId() == null) {
            throw new RuntimeException("到达城市不能为空");
        }
        if (!StringUtils.hasText(dto.getDepartureDate()) || !StringUtils.hasText(dto.getArrivalDate())) {
            throw new RuntimeException("出发日期和到达日期不能为空");
        }

        // ==================== 2. 校验报销单存在且状态为未提交 ====================
        ExpenseReport report = expenseReportMapper.selectById(dto.getReportId());
        if (report == null) {
            throw new RuntimeException("报销单不存在，id=" + dto.getReportId());
        }
        if (report.getStatus() != STATUS_DRAFT) {
            throw new RuntimeException("当前单据状态不允许添加行程，仅未提交状态可操作");
        }
        if (!report.getVersion().equals(dto.getVersion())) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }

        // ==================== 3. 校验出行人和城市存在 ====================
        Employee traveler = employeeMapper.selectById(dto.getTravelerId());
        if (traveler == null) {
            throw new RuntimeException("出行人不存在，travelerId=" + dto.getTravelerId());
        }
        City departureCity = cityMapper.selectById(dto.getDepartureCityId());
        if (departureCity == null) {
            throw new RuntimeException("出发城市不存在，departureCityId=" + dto.getDepartureCityId());
        }
        City arrivalCity = cityMapper.selectById(dto.getArrivalCityId());
        if (arrivalCity == null) {
            throw new RuntimeException("到达城市不存在，arrivalCityId=" + dto.getArrivalCityId());
        }
        if (dto.getDepartureCityId().equals(dto.getArrivalCityId())) {
            throw new RuntimeException("出发城市和到达城市不能相同");
        }

        // ==================== 4. 校验行程日期不与已有行程重叠（同一出行人） ====================
        validateTripDateNoOverlap(dto.getReportId(), dto.getTravelerId(),
                LocalDate.parse(dto.getDepartureDate()), LocalDate.parse(dto.getArrivalDate()), null);

        // ==================== 5. 保存行程 ====================
        Trip trip = new Trip();
        trip.setReportId(dto.getReportId());
        trip.setTravelerId(dto.getTravelerId());
        trip.setTravelerName(traveler.getEmployeeName());
        trip.setDepartureCityId(dto.getDepartureCityId());
        trip.setDepartureCityName(departureCity.getCityName());
        trip.setArrivalCityId(dto.getArrivalCityId());
        trip.setArrivalCityName(arrivalCity.getCityName());
        trip.setDepartureDate(LocalDate.parse(dto.getDepartureDate()));
        trip.setArrivalDate(LocalDate.parse(dto.getArrivalDate()));
        trip.setTripDescription(dto.getTripDescription());
        trip.setVersion(0);
        trip.setDeleted(0);
        trip.setCreateBy("system");
        tripMapper.insert(trip);
        Long tripId = trip.getId();

        // ==================== 6. 自动生成补助信息及补助日历 ====================
        // 计算补助天数：出发日期到到达日期（含头含尾）
        LocalDate depDate = LocalDate.parse(dto.getDepartureDate());
        LocalDate arrDate = LocalDate.parse(dto.getArrivalDate());
        int subsidyDays = (int) (arrDate.toEpochDay() - depDate.toEpochDay() + 1);

        // 城市类型（来自到达城市）
        Integer cityType = arrivalCity.getCityType();

        // 构建行程路线
        String tripRoute = departureCity.getCityName() + "-" + arrivalCity.getCityName();

        // 根据城市类型计算补助标准
        BigDecimal mealStandard = getMealStandardByCityType(cityType);

        // 补助金额汇总
        BigDecimal totalSubsidy = BigDecimal.ZERO;
        BigDecimal totalMeal = BigDecimal.ZERO;
        BigDecimal totalTransport = BigDecimal.ZERO;
        BigDecimal totalCommunication = BigDecimal.ZERO;

        // 补助日历明细列表
        List<SubsidyCalendarDetailVO> calendarVOList = new ArrayList<>();

        for (int i = 0; i < subsidyDays; i++) {
            LocalDate calendarDate = depDate.plusDays(i);
            int weekDay = calendarDate.getDayOfWeek().getValue(); // 1=周一, 7=周日

            // 默认全部选中，金额=标准金额
            SubsidyCalendarDetailVO calVO = new SubsidyCalendarDetailVO();
            calVO.setCalendarDate(calendarDate.toString());
            calVO.setWeekDay(weekDay);
            calVO.setMealSelected(true);
            calVO.setMealStandard(mealStandard);
            calVO.setMealAmount(mealStandard);
            calVO.setTransportSelected(true);
            calVO.setTransportStandard(TRANSPORT_STANDARD);
            calVO.setTransportAmount(TRANSPORT_STANDARD);
            calVO.setCommunicationSelected(true);
            calVO.setCommunicationStandard(COMMUNICATION_STANDARD);
            calVO.setCommunicationAmount(COMMUNICATION_STANDARD);
            calVO.setVersion(0);
            calendarVOList.add(calVO);
        }

        // 计算补助汇总金额
        BigDecimal perDayStandard = mealStandard.add(TRANSPORT_STANDARD).add(COMMUNICATION_STANDARD);
        BigDecimal totalStandard = perDayStandard.multiply(new BigDecimal(subsidyDays));

        // 构建补助汇总记录
        Subsidy subsidy = new Subsidy();
        subsidy.setReportId(dto.getReportId());
        subsidy.setTripId(tripId);
        subsidy.setTravelerId(dto.getTravelerId());
        subsidy.setTravelerName(traveler.getEmployeeName());
        subsidy.setDepartureDate(depDate);
        subsidy.setArrivalDate(arrDate);
        subsidy.setSubsidyDays(subsidyDays);
        subsidy.setTripRoute(tripRoute);
        subsidy.setSubsidyCity(arrivalCity.getCityName());
        subsidy.setCityType(cityType);
        subsidy.setApplyAmount(totalStandard);
        subsidy.setSubsidyAmount(totalStandard);
        subsidy.setVersion(0);
        subsidy.setDeleted(0);
        subsidy.setCreateBy("system");
        subsidyMapper.insert(subsidy);
        Long subsidyId = subsidy.getId();

        totalMeal = mealStandard.multiply(new BigDecimal(subsidyDays));
        totalTransport = TRANSPORT_STANDARD.multiply(new BigDecimal(subsidyDays));
        totalCommunication = COMMUNICATION_STANDARD.multiply(new BigDecimal(subsidyDays));
        totalSubsidy = totalMeal.add(totalTransport).add(totalCommunication);

        // ==================== 6.1 持久化补助日历明细 ====================
        for (SubsidyCalendarDetailVO calVO : calendarVOList) {
            SubsidyCalendar calendar = new SubsidyCalendar();
            calendar.setSubsidyId(subsidyId);
            calendar.setReportId(dto.getReportId());
            calendar.setCalendarDate(LocalDate.parse(calVO.getCalendarDate()));
            calendar.setWeekDay(calVO.getWeekDay());
            calendar.setMealSelected(calVO.getMealSelected() ? 1 : 0);
            calendar.setMealStandard(calVO.getMealStandard());
            calendar.setMealAmount(calVO.getMealAmount());
            calendar.setTransportSelected(calVO.getTransportSelected() ? 1 : 0);
            calendar.setTransportStandard(calVO.getTransportStandard());
            calendar.setTransportAmount(calVO.getTransportAmount());
            calendar.setCommunicationSelected(calVO.getCommunicationSelected() ? 1 : 0);
            calendar.setCommunicationStandard(calVO.getCommunicationStandard());
            calendar.setCommunicationAmount(calVO.getCommunicationAmount());
            calendar.setVersion(0);
            calendar.setDeleted(0);
            calendar.setCreateBy("system");
            subsidyCalendarMapper.insert(calendar);
            calVO.setId(calendar.getId());
            calVO.setSubsidyId(subsidyId);
            calVO.setReportId(dto.getReportId());
        }

        // 构建补助汇总 VO
        TripAddResultVO.SubsidySummaryVO subsidySummary = new TripAddResultVO.SubsidySummaryVO();
        subsidySummary.setId(subsidyId);
        subsidySummary.setReportId(dto.getReportId());
        subsidySummary.setTripId(tripId);
        subsidySummary.setTravelerId(dto.getTravelerId());
        subsidySummary.setTravelerName(traveler.getEmployeeName());
        subsidySummary.setDepartureDate(depDate.toString());
        subsidySummary.setArrivalDate(arrDate.toString());
        subsidySummary.setSubsidyDays(subsidyDays);
        subsidySummary.setTripRoute(tripRoute);
        subsidySummary.setSubsidyCity(arrivalCity.getCityName());
        subsidySummary.setCityType(cityType);
        subsidySummary.setApplyAmount(totalStandard);
        subsidySummary.setSubsidyAmount(totalStandard);
        subsidySummary.setMealAmount(totalMeal);
        subsidySummary.setTransportAmount(totalTransport);
        subsidySummary.setCommunicationAmount(totalCommunication);
        subsidySummary.setVersion(0);
        List<TripAddResultVO.SubsidySummaryVO> subsidyList = new ArrayList<>();
        subsidyList.add(subsidySummary);

        // ==================== 7. 构建返回结果 ====================
        TripAddResultVO result = new TripAddResultVO();
        result.setTripId(tripId);
        result.setSubsidyList(subsidyList);
        result.setSubsidyCalendarList(calendarVOList);
        result.setTotalSubsidyAmount(totalSubsidy);
        result.setMealSubsidyAmount(totalMeal);
        result.setTransportSubsidyAmount(totalTransport);
        result.setCommunicationSubsidyAmount(totalCommunication);
        return result;
    }

    /**
     * 行程编辑（3.2 TRIP_UPDATE）
     * 独立接口：编辑已有行程，自动重新生成补助信息和日历
     */
    @Transactional(rollbackFor = Exception.class)
    public TripAddResultVO tripUpdate(TripUpdateDTO dto) {
        // ==================== 1. 参数校验 ====================
        Long tripId = dto.getTripId() != null ? dto.getTripId() : dto.getId();
        if (dto.getReportId() == null) {
            throw new RuntimeException("报销单ID不能为空");
        }
        if (dto.getVersion() == null) {
            throw new RuntimeException("版本号不能为空");
        }
        if (tripId == null) {
            throw new RuntimeException("行程ID不能为空");
        }
        if (dto.getTripVersion() == null) {
            throw new RuntimeException("行程版本号不能为空");
        }
        if (dto.getTravelerId() == null) {
            throw new RuntimeException("出行人不能为空");
        }
        if (dto.getDepartureCityId() == null) {
            throw new RuntimeException("出发城市不能为空");
        }
        if (dto.getArrivalCityId() == null) {
            throw new RuntimeException("到达城市不能为空");
        }
        if (!StringUtils.hasText(dto.getDepartureDate()) || !StringUtils.hasText(dto.getArrivalDate())) {
            throw new RuntimeException("出发日期和到达日期不能为空");
        }

        // ==================== 2. 校验报销单存在且状态为未提交 ====================
        ExpenseReport report = expenseReportMapper.selectById(dto.getReportId());
        if (report == null) {
            throw new RuntimeException("报销单不存在，id=" + dto.getReportId());
        }
        if (report.getStatus() != STATUS_DRAFT) {
            throw new RuntimeException("当前单据状态不允许编辑行程，仅未提交状态可操作");
        }
        if (!report.getVersion().equals(dto.getVersion())) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }

        // ==================== 3. 校验行程存在且乐观锁匹配 ====================
        Trip existingTrip = tripMapper.selectById(tripId);
        if (existingTrip == null) {
            throw new RuntimeException("行程不存在，tripId=" + tripId);
        }
        if (!existingTrip.getVersion().equals(dto.getTripVersion())) {
            throw new RuntimeException("行程数据已变更，请刷新后重试");
        }
        if (existingTrip.getDeleted() != null && existingTrip.getDeleted() == 1) {
            throw new RuntimeException("行程已被删除，无法编辑");
        }

        // ==================== 4. 校验出行人和城市存在 ====================
        Employee traveler = employeeMapper.selectById(dto.getTravelerId());
        if (traveler == null) {
            throw new RuntimeException("出行人不存在，travelerId=" + dto.getTravelerId());
        }
        City departureCity = cityMapper.selectById(dto.getDepartureCityId());
        if (departureCity == null) {
            throw new RuntimeException("出发城市不存在，departureCityId=" + dto.getDepartureCityId());
        }
        City arrivalCity = cityMapper.selectById(dto.getArrivalCityId());
        if (arrivalCity == null) {
            throw new RuntimeException("到达城市不存在，arrivalCityId=" + dto.getArrivalCityId());
        }
        if (dto.getDepartureCityId().equals(dto.getArrivalCityId())) {
            throw new RuntimeException("出发城市和到达城市不能相同");
        }

        // ==================== 5. 校验行程日期不与已有行程重叠（排除自身） ====================
        validateTripDateNoOverlap(dto.getReportId(), dto.getTravelerId(),
                LocalDate.parse(dto.getDepartureDate()), LocalDate.parse(dto.getArrivalDate()), tripId);

        // ==================== 6. 更新行程 ====================
        Trip updateTrip = new Trip();
        updateTrip.setId(tripId);
        updateTrip.setTravelerId(dto.getTravelerId());
        updateTrip.setTravelerName(traveler.getEmployeeName());
        updateTrip.setDepartureCityId(dto.getDepartureCityId());
        updateTrip.setDepartureCityName(departureCity.getCityName());
        updateTrip.setArrivalCityId(dto.getArrivalCityId());
        updateTrip.setArrivalCityName(arrivalCity.getCityName());
        updateTrip.setDepartureDate(LocalDate.parse(dto.getDepartureDate()));
        updateTrip.setArrivalDate(LocalDate.parse(dto.getArrivalDate()));
        updateTrip.setTripDescription(dto.getTripDescription());
        updateTrip.setVersion(dto.getTripVersion());
        updateTrip.setUpdateBy("system");
        int rows = tripMapper.updateById(updateTrip);
        if (rows == 0) {
            throw new RuntimeException("行程数据已变更，请刷新后重试");
        }

        // ==================== 7. 逻辑删除原补助和补助日历 ====================
        // 7.1 删除原补助日历
        LambdaQueryWrapper<SubsidyCalendar> calendarWrapper = new LambdaQueryWrapper<>();
        calendarWrapper.eq(SubsidyCalendar::getReportId, dto.getReportId());
        List<SubsidyCalendar> oldCalendars = subsidyCalendarMapper.selectList(calendarWrapper);
        if (oldCalendars != null) {
            for (SubsidyCalendar cal : oldCalendars) {
                Subsidy oldSubsidy = subsidyMapper.selectById(cal.getSubsidyId());
                if (oldSubsidy != null && oldSubsidy.getTripId() != null
                        && oldSubsidy.getTripId().equals(tripId)) {
                    subsidyCalendarMapper.delete(new LambdaQueryWrapper<SubsidyCalendar>()
                            .eq(SubsidyCalendar::getId, cal.getId()));
                }
            }
        }

        // 7.2 删除原补助（deleted=记录自身ID，匹配DB唯一键(trip_id,deleted)约定）
        LambdaQueryWrapper<Subsidy> subsidyWrapper = new LambdaQueryWrapper<>();
        subsidyWrapper.eq(Subsidy::getTripId, tripId)
                .eq(Subsidy::getDeleted, 0);
        List<Subsidy> oldSubsidies = subsidyMapper.selectList(subsidyWrapper);
        if (oldSubsidies != null) {
            for (Subsidy s : oldSubsidies) {
                subsidyMapper.update(null, new LambdaUpdateWrapper<Subsidy>()
                        .eq(Subsidy::getId, s.getId())
                        .set(Subsidy::getDeleted, s.getId()));
            }
        }

        // ==================== 8. 重新生成补助信息及补助日历 ====================
        LocalDate depDate = LocalDate.parse(dto.getDepartureDate());
        LocalDate arrDate = LocalDate.parse(dto.getArrivalDate());
        int subsidyDays = (int) (arrDate.toEpochDay() - depDate.toEpochDay() + 1);
        Integer cityType = arrivalCity.getCityType();
        String tripRoute = departureCity.getCityName() + "-" + arrivalCity.getCityName();

        // 根据城市类型计算补助标准
        BigDecimal mealStandard = getMealStandardByCityType(cityType);

        List<SubsidyCalendarDetailVO> calendarVOList = new ArrayList<>();
        for (int i = 0; i < subsidyDays; i++) {
            LocalDate calendarDate = depDate.plusDays(i);
            int weekDay = calendarDate.getDayOfWeek().getValue();

            SubsidyCalendarDetailVO calVO = new SubsidyCalendarDetailVO();
            calVO.setCalendarDate(calendarDate.toString());
            calVO.setWeekDay(weekDay);
            calVO.setMealSelected(true);
            calVO.setMealStandard(mealStandard);
            calVO.setMealAmount(mealStandard);
            calVO.setTransportSelected(true);
            calVO.setTransportStandard(TRANSPORT_STANDARD);
            calVO.setTransportAmount(TRANSPORT_STANDARD);
            calVO.setCommunicationSelected(true);
            calVO.setCommunicationStandard(COMMUNICATION_STANDARD);
            calVO.setCommunicationAmount(COMMUNICATION_STANDARD);
            calVO.setVersion(0);
            calendarVOList.add(calVO);
        }

        BigDecimal perDayStandard = mealStandard.add(TRANSPORT_STANDARD).add(COMMUNICATION_STANDARD);
        BigDecimal totalStandard = perDayStandard.multiply(new BigDecimal(subsidyDays));
        BigDecimal totalMeal = mealStandard.multiply(new BigDecimal(subsidyDays));
        BigDecimal totalTransport = TRANSPORT_STANDARD.multiply(new BigDecimal(subsidyDays));
        BigDecimal totalCommunication = COMMUNICATION_STANDARD.multiply(new BigDecimal(subsidyDays));
        BigDecimal totalSubsidy = totalMeal.add(totalTransport).add(totalCommunication);

        Subsidy subsidy = new Subsidy();
        subsidy.setReportId(dto.getReportId());
        subsidy.setTripId(tripId);
        subsidy.setTravelerId(dto.getTravelerId());
        subsidy.setTravelerName(traveler.getEmployeeName());
        subsidy.setDepartureDate(depDate);
        subsidy.setArrivalDate(arrDate);
        subsidy.setSubsidyDays(subsidyDays);
        subsidy.setTripRoute(tripRoute);
        subsidy.setSubsidyCity(arrivalCity.getCityName());
        subsidy.setCityType(cityType);
        subsidy.setApplyAmount(totalStandard);
        subsidy.setSubsidyAmount(totalStandard);
        subsidy.setVersion(0);
        subsidy.setDeleted(0);
        subsidy.setCreateBy("system");
        subsidyMapper.insert(subsidy);
        Long subsidyId = subsidy.getId();

        // ==================== 8.1 持久化补助日历明细 ====================
        for (SubsidyCalendarDetailVO calVO : calendarVOList) {
            SubsidyCalendar calendar = new SubsidyCalendar();
            calendar.setSubsidyId(subsidyId);
            calendar.setReportId(dto.getReportId());
            calendar.setCalendarDate(LocalDate.parse(calVO.getCalendarDate()));
            calendar.setWeekDay(calVO.getWeekDay());
            calendar.setMealSelected(calVO.getMealSelected() ? 1 : 0);
            calendar.setMealStandard(calVO.getMealStandard());
            calendar.setMealAmount(calVO.getMealAmount());
            calendar.setTransportSelected(calVO.getTransportSelected() ? 1 : 0);
            calendar.setTransportStandard(calVO.getTransportStandard());
            calendar.setTransportAmount(calVO.getTransportAmount());
            calendar.setCommunicationSelected(calVO.getCommunicationSelected() ? 1 : 0);
            calendar.setCommunicationStandard(calVO.getCommunicationStandard());
            calendar.setCommunicationAmount(calVO.getCommunicationAmount());
            calendar.setVersion(0);
            calendar.setDeleted(0);
            calendar.setCreateBy("system");
            subsidyCalendarMapper.insert(calendar);
            calVO.setId(calendar.getId());
            calVO.setSubsidyId(subsidyId);
            calVO.setReportId(dto.getReportId());
        }

        TripAddResultVO.SubsidySummaryVO subsidySummary = new TripAddResultVO.SubsidySummaryVO();
        subsidySummary.setId(subsidyId);
        subsidySummary.setReportId(dto.getReportId());
        subsidySummary.setTripId(tripId);
        subsidySummary.setTravelerId(dto.getTravelerId());
        subsidySummary.setTravelerName(traveler.getEmployeeName());
        subsidySummary.setDepartureDate(depDate.toString());
        subsidySummary.setArrivalDate(arrDate.toString());
        subsidySummary.setSubsidyDays(subsidyDays);
        subsidySummary.setTripRoute(tripRoute);
        subsidySummary.setSubsidyCity(arrivalCity.getCityName());
        subsidySummary.setCityType(cityType);
        subsidySummary.setApplyAmount(totalStandard);
        subsidySummary.setSubsidyAmount(totalStandard);
        subsidySummary.setMealAmount(totalMeal);
        subsidySummary.setTransportAmount(totalTransport);
        subsidySummary.setCommunicationAmount(totalCommunication);
        subsidySummary.setVersion(0);
        List<TripAddResultVO.SubsidySummaryVO> subsidyList = new ArrayList<>();
        subsidyList.add(subsidySummary);

        // ==================== 9. 构建返回结果 ====================
        TripAddResultVO result = new TripAddResultVO();
        result.setTripId(tripId);
        result.setSubsidyList(subsidyList);
        result.setSubsidyCalendarList(calendarVOList);
        result.setTotalSubsidyAmount(totalSubsidy);
        result.setMealSubsidyAmount(totalMeal);
        result.setTransportSubsidyAmount(totalTransport);
        result.setCommunicationSubsidyAmount(totalCommunication);
        return result;
    }

    /**
     * 行程删除（3.3 TRIP_DELETE）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TripAddResultVO tripDelete(TripDeleteDTO dto) {
        // ==================== 1. 参数校验 ====================
        Long tripId = dto.getTripId() != null ? dto.getTripId() : dto.getId();
        if (dto.getReportId() == null) {
            throw new RuntimeException("报销单ID不能为空");
        }
        if (dto.getVersion() == null) {
            throw new RuntimeException("版本号不能为空");
        }
        if (tripId == null) {
            throw new RuntimeException("行程ID不能为空");
        }

        // ==================== 2. 校验报销单存在且状态为未提交 ====================
        ExpenseReport report = expenseReportMapper.selectById(dto.getReportId());
        if (report == null) {
            throw new RuntimeException("报销单不存在，id=" + dto.getReportId());
        }
        if (report.getStatus() != STATUS_DRAFT) {
            throw new RuntimeException("当前单据状态不允许删除行程，仅未提交状态可操作");
        }
        if (!report.getVersion().equals(dto.getVersion())) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }

        // ==================== 3. 校验行程存在 ====================
        Trip trip = tripMapper.selectById(tripId);
        if (trip == null) {
            throw new RuntimeException("行程不存在，tripId=" + tripId);
        }
        if (trip.getDeleted() != null && trip.getDeleted() == 1) {
            throw new RuntimeException("行程已被删除，无法重复删除");
        }

        // ==================== 4. 逻辑删除关联的补助日历 ====================
        LambdaQueryWrapper<SubsidyCalendar> calendarWrapper = new LambdaQueryWrapper<>();
        calendarWrapper.eq(SubsidyCalendar::getReportId, dto.getReportId());
        List<SubsidyCalendar> calendars = subsidyCalendarMapper.selectList(calendarWrapper);
        if (calendars != null) {
            for (SubsidyCalendar cal : calendars) {
                Subsidy oldSubsidy = subsidyMapper.selectById(cal.getSubsidyId());
                if (oldSubsidy != null && oldSubsidy.getTripId() != null
                        && oldSubsidy.getTripId().equals(tripId)) {
                    subsidyCalendarMapper.delete(new LambdaQueryWrapper<SubsidyCalendar>()
                            .eq(SubsidyCalendar::getId, cal.getId()));
                }
            }
        }

        // ==================== 5. 逻辑删除关联的补助（deleted=记录自身ID，匹配DB唯一键(trip_id,deleted)约定） ====================
        LambdaQueryWrapper<Subsidy> subsidyWrapper = new LambdaQueryWrapper<>();
        subsidyWrapper.eq(Subsidy::getTripId, tripId)
                .eq(Subsidy::getDeleted, 0);
        List<Subsidy> subsidies = subsidyMapper.selectList(subsidyWrapper);
        if (subsidies != null) {
            for (Subsidy s : subsidies) {
                subsidyMapper.update(null, new LambdaUpdateWrapper<Subsidy>()
                        .eq(Subsidy::getId, s.getId())
                        .set(Subsidy::getDeleted, s.getId()));
            }
        }

        // ==================== 6. 逻辑删除行程 ====================
        Trip deleteTrip = new Trip();
        deleteTrip.setId(tripId);
        deleteTrip.setDeleted(1);
        deleteTrip.setUpdateBy("system");
        tripMapper.updateById(deleteTrip);

        // ==================== 7. 重新计算费用合计 ====================
        return calcTotalAmount(dto.getReportId());
    }

    /**
     * 行程复制数据（3.4 TRIP_COPY_DATA）
     * 根据源行程ID返回结构数据（不含日期），用于前端回填表单
     */
    public TripCopyDataVO tripCopyData(TripCopyDataDTO dto) {
        // ==================== 1. 参数校验 ====================
        if (dto.getId() == null) {
            throw new RuntimeException("源行程ID不能为空");
        }

        // ==================== 2. 查询源行程 ====================
        Trip sourceTrip = tripMapper.selectById(dto.getId());
        if (sourceTrip == null) {
            throw new RuntimeException("源行程不存在，id=" + dto.getId());
        }

        // ==================== 3. 构建返回结果（不含日期字段） ====================
        TripCopyDataVO vo = new TripCopyDataVO();
        vo.setTravelerId(sourceTrip.getTravelerId());
        vo.setTravelerName(sourceTrip.getTravelerName());
        vo.setDepartureCityId(sourceTrip.getDepartureCityId());
        vo.setDepartureCityName(sourceTrip.getDepartureCityName());
        vo.setArrivalCityId(sourceTrip.getArrivalCityId());
        vo.setArrivalCityName(sourceTrip.getArrivalCityName());
        vo.setTripDescription(sourceTrip.getTripDescription());
        return vo;
    }

    /**
     * 校验当前行程日期与已有行程是否重叠（同一出行人）
     *
     * @param reportId      报销单ID
     * @param travelerId    出行人ID
     * @param departureDate 新出发日期
     * @param arrivalDate   新到达日期
     * @param excludeTripId 排除的行程ID（编辑时排除自身），新增时为null
     */
    private void validateTripDateNoOverlap(Long reportId, Long travelerId,
                                           LocalDate departureDate, LocalDate arrivalDate, Long excludeTripId) {
        LambdaQueryWrapper<Trip> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Trip::getReportId, reportId);
        wrapper.eq(Trip::getTravelerId, travelerId);
        wrapper.eq(Trip::getDeleted, 0);
        if (excludeTripId != null) {
            wrapper.ne(Trip::getId, excludeTripId);
        }
        List<Trip> existingTrips = tripMapper.selectList(wrapper);

        if (existingTrips != null) {
            for (Trip existing : existingTrips) {
                LocalDate existStart = existing.getDepartureDate();
                LocalDate existEnd = existing.getArrivalDate();
                if (existStart == null || existEnd == null) {
                    continue;
                }
                // 检查日期范围是否有重叠
                if (!departureDate.isAfter(existEnd) && !arrivalDate.isBefore(existStart)) {
                    throw new RuntimeException("出行人的行程日期存在重叠，请检查行程日期");
                }
            }
        }
    }

    /**
     * 根据城市类型获取餐费补助标准
     * 一线城市100元/天，二线城市80元/天，三线城市50元/天
     */
    private BigDecimal getMealStandardByCityType(Integer cityType) {
        if (cityType == null) {
            return BigDecimal.ZERO;
        }
        switch (cityType) {
            case CITY_TYPE_FIRST_TIER:
                return MEAL_STANDARD_FIRST;
            case CITY_TYPE_SECOND_TIER:
                return MEAL_STANDARD_SECOND;
            case CITY_TYPE_THIRD_TIER:
                return MEAL_STANDARD_THIRD;
            default:
                return BigDecimal.ZERO;
        }
    }

    /**
     * 重新计算报销单的费用合计
     * 从补助日历中汇总所有补助金额
     */
    private TripAddResultVO calcTotalAmount(Long reportId) {
        LambdaQueryWrapper<SubsidyCalendar> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SubsidyCalendar::getReportId, reportId);
        wrapper.eq(SubsidyCalendar::getDeleted, 0);
        List<SubsidyCalendar> calendars = subsidyCalendarMapper.selectList(wrapper);

        BigDecimal totalMeal = BigDecimal.ZERO;
        BigDecimal totalTransport = BigDecimal.ZERO;
        BigDecimal totalCommunication = BigDecimal.ZERO;

        if (calendars != null) {
            for (SubsidyCalendar cal : calendars) {
                if (cal.getMealSelected() != null && cal.getMealSelected() == 1 && cal.getMealAmount() != null) {
                    totalMeal = totalMeal.add(cal.getMealAmount());
                }
                if (cal.getTransportSelected() != null && cal.getTransportSelected() == 1 && cal.getTransportAmount() != null) {
                    totalTransport = totalTransport.add(cal.getTransportAmount());
                }
                if (cal.getCommunicationSelected() != null && cal.getCommunicationSelected() == 1 && cal.getCommunicationAmount() != null) {
                    totalCommunication = totalCommunication.add(cal.getCommunicationAmount());
                }
            }
        }

        BigDecimal totalSubsidy = totalMeal.add(totalTransport).add(totalCommunication);

        TripAddResultVO result = new TripAddResultVO();
        result.setTotalSubsidyAmount(totalSubsidy);
        result.setMealSubsidyAmount(totalMeal);
        result.setTransportSubsidyAmount(totalTransport);
        result.setCommunicationSubsidyAmount(totalCommunication);
        return result;
    }
}
