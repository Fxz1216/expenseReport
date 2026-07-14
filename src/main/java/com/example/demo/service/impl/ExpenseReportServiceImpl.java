package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.demo.dto.ExpenseReportQueryDTO;
import com.example.demo.dto.ExpenseReportSaveDTO;
import com.example.demo.dto.ExpenseReportSubmitDTO;
import com.example.demo.dto.ExpenseReportUpdateDTO;
import com.example.demo.dto.ExpenseReportDeleteDTO;
import com.example.demo.dto.ExpenseReportInvalidateDTO;
import com.example.demo.dto.ExpenseReportWithdrawDTO;
import com.example.demo.dto.SubsidyCalendarSaveDTO;
import com.example.demo.dto.TripSaveDTO;
import com.example.demo.entity.*;
import com.example.demo.mapper.*;
import com.example.demo.service.ExpenseReportService;
import com.example.demo.service.ReportNoService;
import com.example.demo.vo.ExpenseReportDetailVO;
import com.example.demo.vo.ExpenseReportSaveVO;
import com.example.demo.vo.ExpenseReportVO;
import com.example.demo.vo.PageVO;
import com.example.demo.vo.SubsidyCalendarDetailVO;
import com.example.demo.vo.SubsidyDetailVO;
import com.example.demo.vo.TripDetailVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ExpenseReportServiceImpl implements ExpenseReportService {

    /** 报销单状态：草稿 */
    private static final int STATUS_DRAFT = 1;
    /** 报销单状态：审批中 */
    private static final int STATUS_APPROVING = 2;
    /** 报销单状态：审批通过 */
    private static final int STATUS_APPROVED = 3;
    /** 报销单状态：已完成（放款后，由审批系统回调设置） */
    private static final int STATUS_COMPLETED = 4;
    /** 报销单状态：已作废 */
    private static final int STATUS_INVALIDATED = 5;

    /** 餐费补助标准 */
    private static final BigDecimal MEAL_STANDARD_FIRST = new BigDecimal("100.00");
    private static final BigDecimal MEAL_STANDARD_SECOND = new BigDecimal("80.00");
    private static final BigDecimal MEAL_STANDARD_THIRD = new BigDecimal("50.00");
    /** 交通补助标准：40元/天 */
    private static final BigDecimal TRANSPORT_STANDARD = new BigDecimal("40.00");
    /** 通讯补助标准：40元/天 */
    private static final BigDecimal COMMUNICATION_STANDARD = new BigDecimal("40.00");

    @Resource
    private ExpenseReportMapper expenseReportMapper;
    @Resource
    private ReportNoService reportNoService;
    @Resource
    private EmployeeMapper employeeMapper;
    @Resource
    private DepartmentMapper departmentMapper;
    @Resource
    private CompanyMapper companyMapper;
    @Resource
    private BusinessTypeMapper businessTypeMapper;
    @Resource
    private CityMapper cityMapper;
    @Resource
    private TripMapper tripMapper;
    @Resource
    private SubsidyMapper subsidyMapper;
    @Resource
    private SubsidyCalendarMapper subsidyCalendarMapper;

    @Override
    public PageVO<ExpenseReportVO> getReportList(ExpenseReportQueryDTO query) {
        // 查询总数
        int total = expenseReportMapper.selectReportCount(query);
        // 查询当前页数据
        List<ExpenseReportVO> rows = expenseReportMapper.selectReportList(query);
        return new PageVO<>((long) total, rows);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpenseReportSaveVO saveReport(ExpenseReportSaveDTO dto) {
        // ==================== 1. 非空校验 ====================
        validateRequiredFields(dto);

        // ==================== 2. 关联数据存在性校验 ====================
        // 校验报销人
        Employee employee = employeeMapper.selectById(dto.getReporterId());
        if (employee == null) {
            throw new RuntimeException("报销人不存在，reporterId=" + dto.getReporterId());
        }
        // 校验部门
        Department department = departmentMapper.selectById(dto.getDepartmentId());
        if (department == null) {
            throw new RuntimeException("部门不存在，departmentId=" + dto.getDepartmentId());
        }
        // 校验公司
        Company company = companyMapper.selectById(dto.getCompanyId());
        if (company == null) {
            throw new RuntimeException("公司不存在，companyId=" + dto.getCompanyId());
        }
        // 校验业务类型
        BusinessType businessType = businessTypeMapper.selectById(dto.getBusinessTypeId());
        if (businessType == null) {
            throw new RuntimeException("业务类型不存在，businessTypeId=" + dto.getBusinessTypeId());
        }
        // 校验业务类型是否为叶子节点
        validateBusinessTypeLeafNode(dto.getBusinessTypeId());

        // 校验行程中的出行人和城市
        if (dto.getTrips() != null) {
            for (TripSaveDTO tripDTO : dto.getTrips()) {
                if (tripDTO.getTravelerId() != null) {
                    Employee traveler = employeeMapper.selectById(tripDTO.getTravelerId());
                    if (traveler == null) {
                        throw new RuntimeException("出行人不存在，travelerId=" + tripDTO.getTravelerId());
                    }
                }
                if (tripDTO.getDepartureCityId() != null) {
                    City departureCity = cityMapper.selectById(tripDTO.getDepartureCityId());
                    if (departureCity == null) {
                        throw new RuntimeException("出发城市不存在，departureCityId=" + tripDTO.getDepartureCityId());
                    }
                }
                if (tripDTO.getArrivalCityId() != null) {
                    City arrivalCity = cityMapper.selectById(tripDTO.getArrivalCityId());
                    if (arrivalCity == null) {
                        throw new RuntimeException("到达城市不存在，arrivalCityId=" + tripDTO.getArrivalCityId());
                    }
                }
            }
        }

        // ==================== 3. 生成报销单号 ====================
        String reportNo = reportNoService.generateReportNo();

        // ==================== 4. 构建并保存报销单 ====================
        ExpenseReport report = new ExpenseReport();
        report.setReportNo(reportNo);
        report.setTitle(dto.getTitle());
        report.setTravelReason(dto.getTravelReason());
        report.setReporterId(employee.getId());
        report.setReporterName(employee.getEmployeeName());
        report.setDepartmentId(department.getId());
        report.setDepartmentName(department.getDepartmentName());
        report.setCompanyId(company.getId());
        report.setCompanyName(company.getCompanyName());
        report.setBusinessTypeId(businessType.getId());
        report.setBusinessTypeName(buildBusinessTypeFullPath(businessType));
        report.setRemark(dto.getRemark());
        report.setStatus(STATUS_DRAFT);
        report.setVersion(0);
        report.setTotalSubsidyAmount(BigDecimal.ZERO);
        report.setMealSubsidyAmount(BigDecimal.ZERO);
        report.setTransportSubsidyAmount(BigDecimal.ZERO);
        report.setCommunicationSubsidyAmount(BigDecimal.ZERO);
        report.setDeleted(0);
        report.setCreateBy("system");
        expenseReportMapper.insert(report);
        Long reportId = report.getId();

        // ==================== 5. 保存行程 ====================
        // tripIdToDbIdMap: 前端传入的 tripId -> 数据库生成的 trip ID
        Map<Long, Long> tripIdToDbIdMap = new HashMap<>();
        if (dto.getTrips() != null) {
            for (int i = 0; i < dto.getTrips().size(); i++) {
                TripSaveDTO tripDTO = dto.getTrips().get(i);
                Trip trip = new Trip();
                trip.setReportId(reportId);
                trip.setTravelerId(tripDTO.getTravelerId());
                // 查询出行人姓名
                Employee traveler = employeeMapper.selectById(tripDTO.getTravelerId());
                if (traveler != null) {
                    trip.setTravelerName(traveler.getEmployeeName());
                }
                trip.setDepartureCityId(tripDTO.getDepartureCityId());
                // 查询出发城市名
                City departureCity = cityMapper.selectById(tripDTO.getDepartureCityId());
                if (departureCity != null) {
                    trip.setDepartureCityName(departureCity.getCityName());
                }
                trip.setArrivalCityId(tripDTO.getArrivalCityId());
                // 查询到达城市名
                City arrivalCity = cityMapper.selectById(tripDTO.getArrivalCityId());
                if (arrivalCity != null) {
                    trip.setArrivalCityName(arrivalCity.getCityName());
                }
                if (StringUtils.hasText(tripDTO.getDepartureDate())) {
                    trip.setDepartureDate(LocalDate.parse(tripDTO.getDepartureDate()));
                }
                if (StringUtils.hasText(tripDTO.getArrivalDate())) {
                    trip.setArrivalDate(LocalDate.parse(tripDTO.getArrivalDate()));
                }
                trip.setTripDescription(tripDTO.getTripDescription());
                trip.setVersion(0);
                trip.setDeleted(0);
                trip.setCreateBy("system");
                tripMapper.insert(trip);
                // 使用前端传入的 tripId 作为 key，兼容新建时临时 ID 和编辑时真实 DB ID
                // 注意: 使用负数索引作为 fallback，避免与真实 tripId=0 冲突
                tripIdToDbIdMap.put(tripDTO.getTripId() != null ? tripDTO.getTripId() : -(long)(i + 1), trip.getId());
            }
        }

        // ==================== 6. 保存补助和补助日历 ====================
        BigDecimal totalSubsidy = BigDecimal.ZERO;
        BigDecimal totalMeal = BigDecimal.ZERO;
        BigDecimal totalTransport = BigDecimal.ZERO;
        BigDecimal totalCommunication = BigDecimal.ZERO;

        if (dto.getSubsidyCalendarList() != null && !dto.getSubsidyCalendarList().isEmpty()) {
            // 按行程分组补助日历
            Map<Long, List<SubsidyCalendarSaveDTO>> groupedByTrip = new HashMap<>();
            for (SubsidyCalendarSaveDTO calDTO : dto.getSubsidyCalendarList()) {
                groupedByTrip.computeIfAbsent(calDTO.getTripId(), k -> new ArrayList<>()).add(calDTO);
            }

            for (Map.Entry<Long, List<SubsidyCalendarSaveDTO>> entry : groupedByTrip.entrySet()) {
                Long frontendTripId = entry.getKey();
                List<SubsidyCalendarSaveDTO> calendarList = entry.getValue();
                // 用前端 tripId 查找数据库生成的 trip ID
                Long tripDbId = tripIdToDbIdMap.get(frontendTripId);
                if (tripDbId == null) {
                    log.warn("补助日历映射失败：前端 tripId={} 在 tripIdToDbIdMap 中未找到对应数据库ID，跳过该行程的 {} 条日历记录",
                            frontendTripId, calendarList.size());
                    continue;
                }

                // 用前端 tripId 查找对应的行程数据
                TripSaveDTO tripDTO = null;
                if (dto.getTrips() != null) {
                    for (TripSaveDTO t : dto.getTrips()) {
                        if (t.getTripId() != null && t.getTripId().equals(frontendTripId)) {
                            tripDTO = t;
                            break;
                        }
                    }
                }
                if (tripDTO == null) {
                    log.warn("补助日历映射失败：前端 tripId={} 在 trips 列表中未找到对应行程，跳过 {} 条日历记录",
                            frontendTripId, calendarList.size());
                    continue;
                }
                Employee traveler = employeeMapper.selectById(tripDTO.getTravelerId());
                City arrivalCity = cityMapper.selectById(tripDTO.getArrivalCityId());

                // 计算该行程的补助汇总
                BigDecimal tripApplyAmount = BigDecimal.ZERO;
                for (SubsidyCalendarSaveDTO cal : calendarList) {
                    if (Boolean.TRUE.equals(cal.getMealSelected()) && cal.getMealAmount() != null) {
                        tripApplyAmount = tripApplyAmount.add(cal.getMealAmount());
                    }
                    if (Boolean.TRUE.equals(cal.getTransportSelected()) && cal.getTransportAmount() != null) {
                        tripApplyAmount = tripApplyAmount.add(cal.getTransportAmount());
                    }
                    if (Boolean.TRUE.equals(cal.getCommunicationSelected()) && cal.getCommunicationAmount() != null) {
                        tripApplyAmount = tripApplyAmount.add(cal.getCommunicationAmount());
                    }
                }

                // 构建补助汇总记录
                Subsidy subsidy = new Subsidy();
                subsidy.setReportId(reportId);
                subsidy.setTripId(tripDbId);
                subsidy.setTravelerId(tripDTO.getTravelerId());
                subsidy.setTravelerName(traveler != null ? traveler.getEmployeeName() : null);
                subsidy.setDepartureDate(tripDTO.getDepartureDate() != null ? LocalDate.parse(tripDTO.getDepartureDate()) : null);
                subsidy.setArrivalDate(tripDTO.getArrivalDate() != null ? LocalDate.parse(tripDTO.getArrivalDate()) : null);
                // 计算补助天数
                if (subsidy.getDepartureDate() != null && subsidy.getArrivalDate() != null) {
                    subsidy.setSubsidyDays((int) (subsidy.getArrivalDate().toEpochDay() - subsidy.getDepartureDate().toEpochDay() + 1));
                }
                // 行程路线
                String route = "";
                City departureCity = cityMapper.selectById(tripDTO.getDepartureCityId());
                if (departureCity != null && arrivalCity != null) {
                    route = departureCity.getCityName() + "-" + arrivalCity.getCityName();
                }
                subsidy.setTripRoute(route);
                subsidy.setSubsidyCity(arrivalCity != null ? arrivalCity.getCityName() : null);
                subsidy.setCityType(arrivalCity != null ? arrivalCity.getCityType() : null);
                subsidy.setApplyAmount(tripApplyAmount);
                subsidy.setSubsidyAmount(tripApplyAmount); // 首次保存时申请金额等于补助金额
                subsidy.setVersion(0);
                subsidy.setDeleted(0);
                subsidy.setCreateBy("system");
                subsidyMapper.insert(subsidy);
                Long subsidyId = subsidy.getId();

                // 保存补助日历明细
                BigDecimal tripMeal = BigDecimal.ZERO;
                BigDecimal tripTransport = BigDecimal.ZERO;
                BigDecimal tripCommunication = BigDecimal.ZERO;

                for (SubsidyCalendarSaveDTO cal : calendarList) {
                    SubsidyCalendar sc = new SubsidyCalendar();
                    sc.setSubsidyId(subsidyId);
                    sc.setReportId(reportId);
                    if (StringUtils.hasText(cal.getCalendarDate())) {
                        LocalDate date = LocalDate.parse(cal.getCalendarDate());
                        sc.setCalendarDate(date);
                        sc.setWeekDay(date.getDayOfWeek().getValue()); // 1=周一, 7=周日
                    }
                    sc.setMealSelected(Boolean.TRUE.equals(cal.getMealSelected()) ? 1 : 0);
                    sc.setMealStandard(cal.getMealAmount());
                    sc.setMealAmount(Boolean.TRUE.equals(cal.getMealSelected()) ? cal.getMealAmount() : BigDecimal.ZERO);
                    sc.setTransportSelected(Boolean.TRUE.equals(cal.getTransportSelected()) ? 1 : 0);
                    sc.setTransportStandard(cal.getTransportAmount());
                    sc.setTransportAmount(Boolean.TRUE.equals(cal.getTransportSelected()) ? cal.getTransportAmount() : BigDecimal.ZERO);
                    sc.setCommunicationSelected(Boolean.TRUE.equals(cal.getCommunicationSelected()) ? 1 : 0);
                    sc.setCommunicationStandard(cal.getCommunicationAmount());
                    sc.setCommunicationAmount(Boolean.TRUE.equals(cal.getCommunicationSelected()) ? cal.getCommunicationAmount() : BigDecimal.ZERO);
                    sc.setVersion(0);
                    sc.setDeleted(0);
                    sc.setCreateBy("system");
                    subsidyCalendarMapper.insert(sc);

                    // 累加各类补助
                    if (sc.getMealAmount() != null) tripMeal = tripMeal.add(sc.getMealAmount());
                    if (sc.getTransportAmount() != null) tripTransport = tripTransport.add(sc.getTransportAmount());
                    if (sc.getCommunicationAmount() != null) tripCommunication = tripCommunication.add(sc.getCommunicationAmount());
                }

                // 累加到报销单级别
                totalSubsidy = totalSubsidy.add(tripMeal).add(tripTransport).add(tripCommunication);
                totalMeal = totalMeal.add(tripMeal);
                totalTransport = totalTransport.add(tripTransport);
                totalCommunication = totalCommunication.add(tripCommunication);
            }
        }

        // ==================== 7. 更新报销单的补助汇总金额 ====================
        if (dto.getSubsidyCalendarList() != null && !dto.getSubsidyCalendarList().isEmpty()) {
            ExpenseReport updateReport = new ExpenseReport();
            updateReport.setId(reportId);
            updateReport.setTotalSubsidyAmount(totalSubsidy);
            updateReport.setMealSubsidyAmount(totalMeal);
            updateReport.setTransportSubsidyAmount(totalTransport);
            updateReport.setCommunicationSubsidyAmount(totalCommunication);
            expenseReportMapper.updateById(updateReport);
        }

        // ==================== 8. 构建返回结果 ====================
        ExpenseReportSaveVO vo = new ExpenseReportSaveVO();
        vo.setId(reportId);
        vo.setReportNo(reportNo);
        vo.setVersion(0);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpenseReportSaveVO updateReport(ExpenseReportUpdateDTO dto) {
        // ==================== 1. 校验报销单存在且状态为未提交 ====================
        ExpenseReport existingReport = expenseReportMapper.selectById(dto.getId());
        if (existingReport == null) {
            throw new RuntimeException("报销单不存在，id=" + dto.getId());
        }
        if (existingReport.getStatus() != STATUS_DRAFT) {
            throw new RuntimeException("当前单据状态不允许编辑，仅未提交状态可编辑");
        }

        // ==================== 2. 乐观锁校验 ====================
        if (!existingReport.getVersion().equals(dto.getVersion())) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }

        // ==================== 3. 必填字段校验 ====================
        if (!StringUtils.hasText(dto.getTitle())) {
            throw new RuntimeException("title不能为空");
        }
        if (dto.getReporterId() == null) {
            throw new RuntimeException("reporterId不能为空");
        }
        if (dto.getDepartmentId() == null) {
            throw new RuntimeException("departmentId不能为空");
        }
        if (dto.getCompanyId() == null) {
            throw new RuntimeException("companyId不能为空");
        }
        if (dto.getBusinessTypeId() == null) {
            throw new RuntimeException("businessTypeId不能为空");
        }

        // ==================== 4. 关联数据存在性校验 ====================
        Employee employee = employeeMapper.selectById(dto.getReporterId());
        if (employee == null) {
            throw new RuntimeException("报销人不存在，reporterId=" + dto.getReporterId());
        }
        Department department = departmentMapper.selectById(dto.getDepartmentId());
        if (department == null) {
            throw new RuntimeException("部门不存在，departmentId=" + dto.getDepartmentId());
        }
        Company company = companyMapper.selectById(dto.getCompanyId());
        if (company == null) {
            throw new RuntimeException("公司不存在，companyId=" + dto.getCompanyId());
        }
        BusinessType businessType = businessTypeMapper.selectById(dto.getBusinessTypeId());
        if (businessType == null) {
            throw new RuntimeException("业务类型不存在，businessTypeId=" + dto.getBusinessTypeId());
        }
        // 校验业务类型是否为叶子节点
        validateBusinessTypeLeafNode(dto.getBusinessTypeId());

        // 校验行程中的出行人和城市
        if (dto.getTrips() != null) {
            for (TripSaveDTO tripDTO : dto.getTrips()) {
                if (tripDTO.getTravelerId() != null) {
                    Employee traveler = employeeMapper.selectById(tripDTO.getTravelerId());
                    if (traveler == null) {
                        throw new RuntimeException("出行人不存在，travelerId=" + tripDTO.getTravelerId());
                    }
                }
                if (tripDTO.getDepartureCityId() != null) {
                    City departureCity = cityMapper.selectById(tripDTO.getDepartureCityId());
                    if (departureCity == null) {
                        throw new RuntimeException("出发城市不存在，departureCityId=" + tripDTO.getDepartureCityId());
                    }
                }
                if (tripDTO.getArrivalCityId() != null) {
                    City arrivalCity = cityMapper.selectById(tripDTO.getArrivalCityId());
                    if (arrivalCity == null) {
                        throw new RuntimeException("到达城市不存在，arrivalCityId=" + tripDTO.getArrivalCityId());
                    }
                }
            }
            // 校验行程日期不重复
            validateTripDateOverlap(dto.getTrips());
        }

        Long reportId = dto.getId();

        // ==================== 5. 逻辑删除原行程、原补助、原补助日历 ====================
        // 使用 LambdaUpdateWrapper + .set() 方式，避免 @TableLogic 拦截 entity.update() 中的 deleted 字段
        // 5.1 删除原补助日历
        LambdaUpdateWrapper<SubsidyCalendar> scWrapper = new LambdaUpdateWrapper<>();
        scWrapper.eq(SubsidyCalendar::getReportId, reportId)
                .set(SubsidyCalendar::getDeleted, 1)
                .set(SubsidyCalendar::getUpdateBy, "system");
        subsidyCalendarMapper.update(null, scWrapper);

        // 5.2 删除原补助（注意：t_subsidy.deleted 约定为记录ID值，避免 uk_trip_id 冲突）
        LambdaQueryWrapper<Subsidy> subsidyQueryWrapper = new LambdaQueryWrapper<>();
        subsidyQueryWrapper.eq(Subsidy::getReportId, reportId)
                .eq(Subsidy::getDeleted, 0);
        List<Subsidy> oldSubsidies = subsidyMapper.selectList(subsidyQueryWrapper);
        if (oldSubsidies != null) {
            for (Subsidy s : oldSubsidies) {
                LambdaUpdateWrapper<Subsidy> subsidyUpdateWrapper = new LambdaUpdateWrapper<>();
                subsidyUpdateWrapper.eq(Subsidy::getId, s.getId())
                        .set(Subsidy::getDeleted, s.getId())
                        .set(Subsidy::getUpdateBy, "system");
                subsidyMapper.update(null, subsidyUpdateWrapper);
            }
        }

        // 5.3 删除原行程
        LambdaUpdateWrapper<Trip> tripWrapper = new LambdaUpdateWrapper<>();
        tripWrapper.eq(Trip::getReportId, reportId)
                .set(Trip::getDeleted, 1)
                .set(Trip::getUpdateBy, "system");
        tripMapper.update(null, tripWrapper);

        // ==================== 6. 重新插入行程 ====================
        // tripIdToDbIdMap: 前端传入的 tripId -> 数据库生成的 trip ID
        Map<Long, Long> tripIdToDbIdMap = new HashMap<>();
        if (dto.getTrips() != null) {
            for (int i = 0; i < dto.getTrips().size(); i++) {
                TripSaveDTO tripDTO = dto.getTrips().get(i);
                Trip trip = new Trip();
                trip.setReportId(reportId);
                trip.setTravelerId(tripDTO.getTravelerId());
                Employee traveler = employeeMapper.selectById(tripDTO.getTravelerId());
                if (traveler != null) {
                    trip.setTravelerName(traveler.getEmployeeName());
                }
                trip.setDepartureCityId(tripDTO.getDepartureCityId());
                City departureCity = cityMapper.selectById(tripDTO.getDepartureCityId());
                if (departureCity != null) {
                    trip.setDepartureCityName(departureCity.getCityName());
                }
                trip.setArrivalCityId(tripDTO.getArrivalCityId());
                City arrivalCity = cityMapper.selectById(tripDTO.getArrivalCityId());
                if (arrivalCity != null) {
                    trip.setArrivalCityName(arrivalCity.getCityName());
                }
                if (StringUtils.hasText(tripDTO.getDepartureDate())) {
                    trip.setDepartureDate(LocalDate.parse(tripDTO.getDepartureDate()));
                }
                if (StringUtils.hasText(tripDTO.getArrivalDate())) {
                    trip.setArrivalDate(LocalDate.parse(tripDTO.getArrivalDate()));
                }
                trip.setTripDescription(tripDTO.getTripDescription());
                trip.setVersion(0);
                trip.setDeleted(0);
                trip.setCreateBy("system");
                tripMapper.insert(trip);
                // 使用前端传入的 tripId 作为 key
                // 注意: 使用负数索引作为 fallback，避免与真实 tripId=0 冲突
                tripIdToDbIdMap.put(tripDTO.getTripId() != null ? tripDTO.getTripId() : -(long)(i + 1), trip.getId());
            }
        }

        // ==================== 7. 重新插入补助和补助日历 ====================
        BigDecimal totalSubsidy = BigDecimal.ZERO;
        BigDecimal totalMeal = BigDecimal.ZERO;
        BigDecimal totalTransport = BigDecimal.ZERO;
        BigDecimal totalCommunication = BigDecimal.ZERO;

        if (dto.getSubsidyCalendarList() != null && !dto.getSubsidyCalendarList().isEmpty()) {
            Map<Long, List<SubsidyCalendarSaveDTO>> groupedByTrip = new HashMap<>();
            for (SubsidyCalendarSaveDTO calDTO : dto.getSubsidyCalendarList()) {
                groupedByTrip.computeIfAbsent(calDTO.getTripId(), k -> new ArrayList<>()).add(calDTO);
            }

            for (Map.Entry<Long, List<SubsidyCalendarSaveDTO>> entry : groupedByTrip.entrySet()) {
                Long frontendTripId = entry.getKey();
                List<SubsidyCalendarSaveDTO> calendarList = entry.getValue();
                // 用前端 tripId 查找数据库生成的 trip ID
                Long tripDbId = tripIdToDbIdMap.get(frontendTripId);
                if (tripDbId == null) {
                    log.warn("补助日历映射失败：前端 tripId={} 在 tripIdToDbIdMap 中未找到对应数据库ID，跳过该行程的 {} 条日历记录",
                            frontendTripId, calendarList.size());
                    continue;
                }

                // 用前端 tripId 查找对应的行程数据
                TripSaveDTO tripDTO = null;
                if (dto.getTrips() != null) {
                    for (TripSaveDTO t : dto.getTrips()) {
                        if (t.getTripId() != null && t.getTripId().equals(frontendTripId)) {
                            tripDTO = t;
                            break;
                        }
                    }
                }
                if (tripDTO == null) {
                    log.warn("补助日历映射失败：前端 tripId={} 在 trips 列表中未找到对应行程，跳过 {} 条日历记录",
                            frontendTripId, calendarList.size());
                    continue;
                }
                Employee traveler = employeeMapper.selectById(tripDTO.getTravelerId());
                City arrivalCity = cityMapper.selectById(tripDTO.getArrivalCityId());

                BigDecimal tripApplyAmount = BigDecimal.ZERO;
                for (SubsidyCalendarSaveDTO cal : calendarList) {
                    if (Boolean.TRUE.equals(cal.getMealSelected()) && cal.getMealAmount() != null) {
                        tripApplyAmount = tripApplyAmount.add(cal.getMealAmount());
                    }
                    if (Boolean.TRUE.equals(cal.getTransportSelected()) && cal.getTransportAmount() != null) {
                        tripApplyAmount = tripApplyAmount.add(cal.getTransportAmount());
                    }
                    if (Boolean.TRUE.equals(cal.getCommunicationSelected()) && cal.getCommunicationAmount() != null) {
                        tripApplyAmount = tripApplyAmount.add(cal.getCommunicationAmount());
                    }
                }

                Subsidy subsidy = new Subsidy();
                subsidy.setReportId(reportId);
                subsidy.setTripId(tripDbId);
                subsidy.setTravelerId(tripDTO.getTravelerId());
                subsidy.setTravelerName(traveler != null ? traveler.getEmployeeName() : null);
                subsidy.setDepartureDate(tripDTO.getDepartureDate() != null ? LocalDate.parse(tripDTO.getDepartureDate()) : null);
                subsidy.setArrivalDate(tripDTO.getArrivalDate() != null ? LocalDate.parse(tripDTO.getArrivalDate()) : null);
                if (subsidy.getDepartureDate() != null && subsidy.getArrivalDate() != null) {
                    subsidy.setSubsidyDays((int) (subsidy.getArrivalDate().toEpochDay() - subsidy.getDepartureDate().toEpochDay() + 1));
                }
                String route = "";
                City departureCity = cityMapper.selectById(tripDTO.getDepartureCityId());
                if (departureCity != null && arrivalCity != null) {
                    route = departureCity.getCityName() + "-" + arrivalCity.getCityName();
                }
                subsidy.setTripRoute(route);
                subsidy.setSubsidyCity(arrivalCity != null ? arrivalCity.getCityName() : null);
                subsidy.setCityType(arrivalCity != null ? arrivalCity.getCityType() : null);
                subsidy.setApplyAmount(tripApplyAmount);
                subsidy.setSubsidyAmount(tripApplyAmount);
                subsidy.setVersion(0);
                subsidy.setDeleted(0);
                subsidy.setCreateBy("system");
                subsidyMapper.insert(subsidy);
                Long subsidyId = subsidy.getId();

                BigDecimal tripMeal = BigDecimal.ZERO;
                BigDecimal tripTransport = BigDecimal.ZERO;
                BigDecimal tripCommunication = BigDecimal.ZERO;

                for (SubsidyCalendarSaveDTO cal : calendarList) {
                    SubsidyCalendar sc = new SubsidyCalendar();
                    sc.setSubsidyId(subsidyId);
                    sc.setReportId(reportId);
                    if (StringUtils.hasText(cal.getCalendarDate())) {
                        LocalDate date = LocalDate.parse(cal.getCalendarDate());
                        sc.setCalendarDate(date);
                        sc.setWeekDay(date.getDayOfWeek().getValue());
                    }
                    sc.setMealSelected(Boolean.TRUE.equals(cal.getMealSelected()) ? 1 : 0);
                    sc.setMealStandard(cal.getMealAmount());
                    sc.setMealAmount(Boolean.TRUE.equals(cal.getMealSelected()) ? cal.getMealAmount() : BigDecimal.ZERO);
                    sc.setTransportSelected(Boolean.TRUE.equals(cal.getTransportSelected()) ? 1 : 0);
                    sc.setTransportStandard(cal.getTransportAmount());
                    sc.setTransportAmount(Boolean.TRUE.equals(cal.getTransportSelected()) ? cal.getTransportAmount() : BigDecimal.ZERO);
                    sc.setCommunicationSelected(Boolean.TRUE.equals(cal.getCommunicationSelected()) ? 1 : 0);
                    sc.setCommunicationStandard(cal.getCommunicationAmount());
                    sc.setCommunicationAmount(Boolean.TRUE.equals(cal.getCommunicationSelected()) ? cal.getCommunicationAmount() : BigDecimal.ZERO);
                    sc.setVersion(0);
                    sc.setDeleted(0);
                    sc.setCreateBy("system");
                    subsidyCalendarMapper.insert(sc);

                    if (sc.getMealAmount() != null) tripMeal = tripMeal.add(sc.getMealAmount());
                    if (sc.getTransportAmount() != null) tripTransport = tripTransport.add(sc.getTransportAmount());
                    if (sc.getCommunicationAmount() != null) tripCommunication = tripCommunication.add(sc.getCommunicationAmount());
                }

                totalSubsidy = totalSubsidy.add(tripMeal).add(tripTransport).add(tripCommunication);
                totalMeal = totalMeal.add(tripMeal);
                totalTransport = totalTransport.add(tripTransport);
                totalCommunication = totalCommunication.add(tripCommunication);
            }
        }

        // ==================== 8. 更新报销单主表 ====================
        ExpenseReport updateReport = new ExpenseReport();
        updateReport.setId(reportId);
        updateReport.setTitle(dto.getTitle());
        updateReport.setTravelReason(dto.getTravelReason());
        updateReport.setReporterId(employee.getId());
        updateReport.setReporterName(employee.getEmployeeName());
        updateReport.setDepartmentId(department.getId());
        updateReport.setDepartmentName(department.getDepartmentName());
        updateReport.setCompanyId(company.getId());
        updateReport.setCompanyName(company.getCompanyName());
        updateReport.setBusinessTypeId(businessType.getId());
        updateReport.setBusinessTypeName(buildBusinessTypeFullPath(businessType));
        updateReport.setRemark(dto.getRemark());
        updateReport.setVersion(dto.getVersion());
        updateReport.setTotalSubsidyAmount(totalSubsidy);
        updateReport.setMealSubsidyAmount(totalMeal);
        updateReport.setTransportSubsidyAmount(totalTransport);
        updateReport.setCommunicationSubsidyAmount(totalCommunication);
        updateReport.setUpdateBy("system");
        // updateById 会根据 @Version 注解自动将 version+1
        int rows = expenseReportMapper.updateById(updateReport);
        if (rows == 0) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }

        // ==================== 9. 构建返回结果 ====================
        ExpenseReportSaveVO vo = new ExpenseReportSaveVO();
        vo.setId(reportId);
        vo.setReportNo(existingReport.getReportNo());
        vo.setVersion(dto.getVersion() + 1);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitReport(ExpenseReportSubmitDTO dto) {
        // ==================== 1. 入参非空校验 ====================
        if (dto.getId() == null) {
            throw new RuntimeException("报销单ID不能为空");
        }
        if (dto.getVersion() == null) {
            throw new RuntimeException("版本号不能为空");
        }
        if (dto.getSubsidyCalendarList() == null || dto.getSubsidyCalendarList().isEmpty()) {
            throw new RuntimeException("补助日历数据不能为空");
        }

        // ==================== 2. 校验报销单存在且状态为未提交 ====================
        ExpenseReport existingReport = expenseReportMapper.selectById(dto.getId());
        if (existingReport == null) {
            throw new RuntimeException("报销单不存在，id=" + dto.getId());
        }
        if (existingReport.getStatus() != STATUS_DRAFT) {
            throw new RuntimeException("当前单据状态不允许提交，仅未提交状态可提交");
        }

        // ==================== 3. 乐观锁校验 ====================
        if (!existingReport.getVersion().equals(dto.getVersion())) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }

        // ==================== 4. 后端独立核算补助金额（逐日逐项细粒度比对） ====================
        // 4.1 获取该报销单下所有未被删除的行程，构建 tripId → cityType 映射
        LambdaQueryWrapper<Trip> tripWrapper = new LambdaQueryWrapper<>();
        tripWrapper.eq(Trip::getReportId, dto.getId());
        tripWrapper.eq(Trip::getDeleted, 0);
        List<Trip> trips = tripMapper.selectList(tripWrapper);
        if (trips == null || trips.isEmpty()) {
            throw new RuntimeException("报销单无行程数据，请先添加行程");
        }

        // 构建 tripId → cityType 映射，用于逐日逐项核算
        Map<Long, Integer> tripCityTypeMap = new HashMap<>();
        for (Trip trip : trips) {
            if (trip.getArrivalCityId() != null && !tripCityTypeMap.containsKey(trip.getId())) {
                City arrivalCity = cityMapper.selectById(trip.getArrivalCityId());
                if (arrivalCity != null) {
                    tripCityTypeMap.put(trip.getId(), arrivalCity.getCityType());
                }
            }
        }

        // 4.2 逐日逐项细粒度比对：对每条补助日历明细独立校验
        // 勾选时金额必须 > 0 且 <= 标准金额（防篡改膨胀，允许用户自行核减）
        // 未勾选时金额必须为零（防隐藏收费）
        BigDecimal frontendTotalMeal = BigDecimal.ZERO;
        BigDecimal frontendTotalTransport = BigDecimal.ZERO;
        BigDecimal frontendTotalCommunication = BigDecimal.ZERO;

        for (SubsidyCalendarSaveDTO cal : dto.getSubsidyCalendarList()) {
            // 获取该日历所属行程对应到达城市的类型，确定补助标准
            Integer cityType = tripCityTypeMap.get(cal.getTripId());
            if (cityType == null) {
                throw new RuntimeException("行程城市类型信息缺失，tripId=" + cal.getTripId());
            }

            BigDecimal mealMax = getMealStandardByCityType(cityType);
            BigDecimal transportMax = TRANSPORT_STANDARD;
            BigDecimal communicationMax = COMMUNICATION_STANDARD;

            // --- 餐费核算 ---
            if (Boolean.TRUE.equals(cal.getMealSelected())) {
                // 勾选：金额必须在 (0, 标准] 范围内
                if (cal.getMealAmount() == null
                        || cal.getMealAmount().compareTo(BigDecimal.ZERO) <= 0
                        || cal.getMealAmount().compareTo(mealMax) > 0) {
                    throw new RuntimeException("金额核算不一致，请刷新后重试");
                }
                frontendTotalMeal = frontendTotalMeal.add(cal.getMealAmount());
            } else {
                // 未勾选：金额必须为零
                if (cal.getMealAmount() != null && cal.getMealAmount().compareTo(BigDecimal.ZERO) != 0) {
                    throw new RuntimeException("金额核算不一致，请刷新后重试");
                }
            }

            // --- 交通费核算 ---
            if (Boolean.TRUE.equals(cal.getTransportSelected())) {
                if (cal.getTransportAmount() == null
                        || cal.getTransportAmount().compareTo(BigDecimal.ZERO) <= 0
                        || cal.getTransportAmount().compareTo(transportMax) > 0) {
                    throw new RuntimeException("金额核算不一致，请刷新后重试");
                }
                frontendTotalTransport = frontendTotalTransport.add(cal.getTransportAmount());
            } else {
                if (cal.getTransportAmount() != null && cal.getTransportAmount().compareTo(BigDecimal.ZERO) != 0) {
                    throw new RuntimeException("金额核算不一致，请刷新后重试");
                }
            }

            // --- 通讯费核算 ---
            if (Boolean.TRUE.equals(cal.getCommunicationSelected())) {
                if (cal.getCommunicationAmount() == null
                        || cal.getCommunicationAmount().compareTo(BigDecimal.ZERO) <= 0
                        || cal.getCommunicationAmount().compareTo(communicationMax) > 0) {
                    throw new RuntimeException("金额核算不一致，请刷新后重试");
                }
                frontendTotalCommunication = frontendTotalCommunication.add(cal.getCommunicationAmount());
            } else {
                if (cal.getCommunicationAmount() != null && cal.getCommunicationAmount().compareTo(BigDecimal.ZERO) != 0) {
                    throw new RuntimeException("金额核算不一致，请刷新后重试");
                }
            }
        }

        BigDecimal frontendTotalSubsidy = frontendTotalMeal.add(frontendTotalTransport).add(frontendTotalCommunication);

        // ==================== 5. 更新报销单状态为审批中，写入已验证的前端金额 ====================
        ExpenseReport updateReport = new ExpenseReport();
        updateReport.setId(dto.getId());
        updateReport.setVersion(dto.getVersion());
        updateReport.setStatus(STATUS_APPROVING);
        updateReport.setTotalSubsidyAmount(frontendTotalSubsidy);
        updateReport.setMealSubsidyAmount(frontendTotalMeal);
        updateReport.setTransportSubsidyAmount(frontendTotalTransport);
        updateReport.setCommunicationSubsidyAmount(frontendTotalCommunication);
        updateReport.setUpdateBy("system");
        // updateById 会根据 @Version 注解自动将 version+1
        int rows = expenseReportMapper.updateById(updateReport);
        if (rows == 0) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }
    }

    @Override
    public ExpenseReportDetailVO getReportDetail(Long reportId) {
        // ==================== 1. 校验报销单存在 ====================
        ExpenseReport report = expenseReportMapper.selectById(reportId);
        if (report == null) {
            throw new RuntimeException("报销单不存在，id=" + reportId);
        }

        // ==================== 2. 构建主表信息 ====================
        ExpenseReportDetailVO detail = new ExpenseReportDetailVO();
        detail.setId(report.getId());
        detail.setReportNo(report.getReportNo());
        detail.setTitle(report.getTitle());
        detail.setTravelReason(report.getTravelReason());
        detail.setStatus(report.getStatus());
        detail.setVersion(report.getVersion());
        detail.setReporterId(report.getReporterId());
        detail.setReporterName(report.getReporterName());
        detail.setDepartmentId(report.getDepartmentId());
        detail.setCompanyId(report.getCompanyId());
        detail.setBusinessTypeId(report.getBusinessTypeId());
        detail.setRemark(report.getRemark());
        detail.setTotalSubsidyAmount(report.getTotalSubsidyAmount());
        detail.setMealSubsidyAmount(report.getMealSubsidyAmount());
        detail.setTransportSubsidyAmount(report.getTransportSubsidyAmount());
        detail.setCommunicationSubsidyAmount(report.getCommunicationSubsidyAmount());

        // ==================== 3. 查询行程列表 ====================
        LambdaQueryWrapper<Trip> tripWrapper = new LambdaQueryWrapper<>();
        tripWrapper.eq(Trip::getReportId, reportId);
        tripWrapper.eq(Trip::getDeleted, 0);
        List<Trip> trips = tripMapper.selectList(tripWrapper);
        if (trips != null && !trips.isEmpty()) {
            List<TripDetailVO> tripVOs = new ArrayList<>();
            for (Trip trip : trips) {
                TripDetailVO tripVO = new TripDetailVO();
                tripVO.setId(trip.getId());
                tripVO.setTravelerId(trip.getTravelerId());
                tripVO.setTravelerName(trip.getTravelerName());
                tripVO.setDepartureCityId(trip.getDepartureCityId());
                tripVO.setDepartureCityName(trip.getDepartureCityName());
                tripVO.setArrivalCityId(trip.getArrivalCityId());
                tripVO.setArrivalCityName(trip.getArrivalCityName());
                tripVO.setDepartureDate(trip.getDepartureDate() != null ? trip.getDepartureDate().toString() : null);
                tripVO.setArrivalDate(trip.getArrivalDate() != null ? trip.getArrivalDate().toString() : null);
                tripVO.setTripDescription(trip.getTripDescription());
                tripVO.setVersion(trip.getVersion());
                tripVOs.add(tripVO);
            }
            detail.setTrips(tripVOs);
        }

        // ==================== 4. 查询补助信息列表 ====================
        LambdaQueryWrapper<Subsidy> subsidyWrapper = new LambdaQueryWrapper<>();
        subsidyWrapper.eq(Subsidy::getReportId, reportId);
        subsidyWrapper.eq(Subsidy::getDeleted, 0);
        List<Subsidy> subsidyList = subsidyMapper.selectList(subsidyWrapper);
        if (subsidyList != null && !subsidyList.isEmpty()) {
            List<SubsidyDetailVO> subsidyVOs = new ArrayList<>();
            for (Subsidy subsidy : subsidyList) {
                SubsidyDetailVO subsidyVO = new SubsidyDetailVO();
                subsidyVO.setId(subsidy.getId());
                subsidyVO.setReportId(subsidy.getReportId());
                subsidyVO.setTripId(subsidy.getTripId());
                subsidyVO.setTravelerId(subsidy.getTravelerId());
                subsidyVO.setTravelerName(subsidy.getTravelerName());
                subsidyVO.setDepartureDate(subsidy.getDepartureDate() != null ? subsidy.getDepartureDate().toString() : null);
                subsidyVO.setArrivalDate(subsidy.getArrivalDate() != null ? subsidy.getArrivalDate().toString() : null);
                subsidyVO.setSubsidyDays(subsidy.getSubsidyDays());
                subsidyVO.setTripRoute(subsidy.getTripRoute());
                subsidyVO.setSubsidyCity(subsidy.getSubsidyCity());
                subsidyVO.setCityType(subsidy.getCityType());
                subsidyVO.setApplyAmount(subsidy.getApplyAmount());
                subsidyVO.setSubsidyAmount(subsidy.getSubsidyAmount());
                subsidyVO.setVersion(subsidy.getVersion());
                // 汇总该补助下日历明细的各类金额
                LambdaQueryWrapper<SubsidyCalendar> calWrapper = new LambdaQueryWrapper<>();
                calWrapper.eq(SubsidyCalendar::getSubsidyId, subsidy.getId());
                calWrapper.eq(SubsidyCalendar::getDeleted, 0);
                List<SubsidyCalendar> calRecords = subsidyCalendarMapper.selectList(calWrapper);
                BigDecimal mealAmt = BigDecimal.ZERO;
                BigDecimal transportAmt = BigDecimal.ZERO;
                BigDecimal communicationAmt = BigDecimal.ZERO;
                if (calRecords != null) {
                    for (SubsidyCalendar sc : calRecords) {
                        if (sc.getMealAmount() != null) mealAmt = mealAmt.add(sc.getMealAmount());
                        if (sc.getTransportAmount() != null) transportAmt = transportAmt.add(sc.getTransportAmount());
                        if (sc.getCommunicationAmount() != null) communicationAmt = communicationAmt.add(sc.getCommunicationAmount());
                    }
                }
                subsidyVO.setMealAmount(mealAmt);
                subsidyVO.setTransportAmount(transportAmt);
                subsidyVO.setCommunicationAmount(communicationAmt);
                subsidyVOs.add(subsidyVO);
            }
            detail.setSubsidyList(subsidyVOs);
        }

        // ==================== 5. 查询补助日历列表 ====================
        LambdaQueryWrapper<SubsidyCalendar> calendarWrapper = new LambdaQueryWrapper<>();
        calendarWrapper.eq(SubsidyCalendar::getReportId, reportId);
        calendarWrapper.eq(SubsidyCalendar::getDeleted, 0);
        List<SubsidyCalendar> calendarList = subsidyCalendarMapper.selectList(calendarWrapper);
        if (calendarList != null && !calendarList.isEmpty()) {
            List<SubsidyCalendarDetailVO> calendarVOs = new ArrayList<>();
            for (SubsidyCalendar cal : calendarList) {
                SubsidyCalendarDetailVO calVO = new SubsidyCalendarDetailVO();
                calVO.setId(cal.getId());
                calVO.setSubsidyId(cal.getSubsidyId());
                calVO.setCalendarDate(cal.getCalendarDate() != null ? cal.getCalendarDate().toString() : null);
                calVO.setWeekDay(cal.getWeekDay());
                calVO.setMealSelected(cal.getMealSelected() != null && cal.getMealSelected() == 1);
                calVO.setMealStandard(cal.getMealStandard());
                calVO.setMealAmount(cal.getMealAmount());
                calVO.setTransportSelected(cal.getTransportSelected() != null && cal.getTransportSelected() == 1);
                calVO.setTransportStandard(cal.getTransportStandard());
                calVO.setTransportAmount(cal.getTransportAmount());
                calVO.setCommunicationSelected(cal.getCommunicationSelected() != null && cal.getCommunicationSelected() == 1);
                calVO.setCommunicationStandard(cal.getCommunicationStandard());
                calVO.setCommunicationAmount(cal.getCommunicationAmount());
                calVO.setVersion(cal.getVersion());
                calendarVOs.add(calVO);
            }
            detail.setSubsidyCalendarList(calendarVOs);
        }

        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawReport(ExpenseReportWithdrawDTO dto) {
        // ==================== 1. 入参非空校验 ====================
        if (dto.getId() == null) {
            throw new RuntimeException("报销单ID不能为空");
        }
        if (dto.getVersion() == null) {
            throw new RuntimeException("版本号不能为空");
        }

        // ==================== 2. 校验报销单存在且状态为审批中 ====================
        ExpenseReport existingReport = expenseReportMapper.selectById(dto.getId());
        if (existingReport == null) {
            throw new RuntimeException("报销单不存在，id=" + dto.getId());
        }
        if (existingReport.getStatus() != STATUS_APPROVING) {
            throw new RuntimeException("当前单据状态不允许撤回，仅审批中状态可撤回");
        }

        // ==================== 3. 乐观锁校验 ====================
        if (!existingReport.getVersion().equals(dto.getVersion())) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }

        // ==================== 4. 调用审批系统取消审批（预留） ====================
        // TODO: 接入审批系统后，替换为 actual Feign 调用
        // try {
        //     approvalFeignClient.cancelApproval(existingReport.getReportNo());
        // } catch (Exception e) {
        //     throw new RuntimeException("撤回审批失败，审批系统异常：" + e.getMessage());
        // }

        // ==================== 5. 更新报销单状态为未提交 ====================
        ExpenseReport updateReport = new ExpenseReport();
        updateReport.setId(dto.getId());
        updateReport.setVersion(dto.getVersion());
        updateReport.setStatus(STATUS_DRAFT);
        updateReport.setUpdateBy("system");
        int rows = expenseReportMapper.updateById(updateReport);
        if (rows == 0) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReport(ExpenseReportDeleteDTO dto) {
        // ==================== 1. 入参非空校验 ====================
        if (dto.getId() == null) {
            throw new RuntimeException("报销单ID不能为空");
        }
        if (dto.getVersion() == null) {
            throw new RuntimeException("版本号不能为空");
        }

        // ==================== 2. 校验报销单存在且状态为未提交 ====================
        ExpenseReport existingReport = expenseReportMapper.selectById(dto.getId());
        if (existingReport == null) {
            throw new RuntimeException("报销单不存在，id=" + dto.getId());
        }
        if (existingReport.getStatus() != STATUS_DRAFT) {
            throw new RuntimeException("当前单据状态不允许删除，仅未提交状态可删除");
        }

        // ==================== 3. 乐观锁校验 ====================
        if (!existingReport.getVersion().equals(dto.getVersion())) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }

        Long reportId = dto.getId();

        // ==================== 4. 逻辑删除关联的补助日历 ====================
        LambdaUpdateWrapper<SubsidyCalendar> scWrapper = new LambdaUpdateWrapper<>();
        scWrapper.eq(SubsidyCalendar::getReportId, reportId)
                .set(SubsidyCalendar::getDeleted, 1)
                .set(SubsidyCalendar::getUpdateBy, "system");
        subsidyCalendarMapper.update(null, scWrapper);

        // ==================== 5. 逻辑删除关联的补助（注意：deleted=记录ID，避免 uk_trip_id 冲突） ====================
        LambdaQueryWrapper<Subsidy> subsidyQueryWrapper = new LambdaQueryWrapper<>();
        subsidyQueryWrapper.eq(Subsidy::getReportId, reportId)
                .eq(Subsidy::getDeleted, 0);
        List<Subsidy> oldSubsidies = subsidyMapper.selectList(subsidyQueryWrapper);
        if (oldSubsidies != null) {
            for (Subsidy s : oldSubsidies) {
                LambdaUpdateWrapper<Subsidy> subsidyUpdateWrapper = new LambdaUpdateWrapper<>();
                subsidyUpdateWrapper.eq(Subsidy::getId, s.getId())
                        .set(Subsidy::getDeleted, s.getId())
                        .set(Subsidy::getUpdateBy, "system");
                subsidyMapper.update(null, subsidyUpdateWrapper);
            }
        }

        // ==================== 6. 逻辑删除关联的行程 ====================
        LambdaUpdateWrapper<Trip> tripWrapper = new LambdaUpdateWrapper<>();
        tripWrapper.eq(Trip::getReportId, reportId)
                .set(Trip::getDeleted, 1)
                .set(Trip::getUpdateBy, "system");
        tripMapper.update(null, tripWrapper);

        // ==================== 7. 逻辑删除报销单主表（使用强制设置 deleted=1 + 乐观锁） ====================
        LambdaUpdateWrapper<ExpenseReport> reportWrapper = new LambdaUpdateWrapper<>();
        reportWrapper.eq(ExpenseReport::getId, reportId)
                .eq(ExpenseReport::getVersion, dto.getVersion())
                .set(ExpenseReport::getDeleted, 1)
                .set(ExpenseReport::getUpdateBy, "system");
        int rows = expenseReportMapper.update(null, reportWrapper);
        if (rows == 0) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void invalidateReport(ExpenseReportInvalidateDTO dto) {
        // ==================== 1. 入参非空校验 ====================
        if (dto.getId() == null) {
            throw new RuntimeException("报销单ID不能为空");
        }
        if (dto.getVersion() == null) {
            throw new RuntimeException("版本号不能为空");
        }

        // ==================== 2. 校验报销单存在且状态为未提交或审批通过 ====================
        ExpenseReport existingReport = expenseReportMapper.selectById(dto.getId());
        if (existingReport == null) {
            throw new RuntimeException("报销单不存在，id=" + dto.getId());
        }
        if (existingReport.getStatus() != STATUS_DRAFT && existingReport.getStatus() != STATUS_APPROVED) {
            throw new RuntimeException("当前单据状态不允许作废，仅未提交或审批通过状态可作废");
        }

        // ==================== 3. 乐观锁校验 ====================
        if (!existingReport.getVersion().equals(dto.getVersion())) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }

        // ==================== 4. 更新报销单状态为已作废 ====================
        ExpenseReport updateReport = new ExpenseReport();
        updateReport.setId(dto.getId());
        updateReport.setVersion(dto.getVersion());
        updateReport.setStatus(STATUS_INVALIDATED);
        updateReport.setUpdateBy("system");
        int rows = expenseReportMapper.updateById(updateReport);
        if (rows == 0) {
            throw new RuntimeException("数据已变更，请刷新后重试");
        }
    }

    /**
     * 校验必填字段（用于新建保存）
     */
    private void validateRequiredFields(ExpenseReportSaveDTO dto) {
        if (!StringUtils.hasText(dto.getTitle())) {
            throw new RuntimeException("title不能为空");
        }
        if (dto.getReporterId() == null) {
            throw new RuntimeException("reporterId不能为空");
        }
        if (dto.getDepartmentId() == null) {
            throw new RuntimeException("departmentId不能为空");
        }
        if (dto.getCompanyId() == null) {
            throw new RuntimeException("companyId不能为空");
        }
        if (dto.getBusinessTypeId() == null) {
            throw new RuntimeException("businessTypeId不能为空");
        }
        // 校验行程必填字段
        if (dto.getTrips() != null) {
            for (int i = 0; i < dto.getTrips().size(); i++) {
                TripSaveDTO trip = dto.getTrips().get(i);
                if (trip.getTravelerId() == null) {
                    throw new RuntimeException("行程[" + (i + 1) + "]出行人不能为空");
                }
                if (trip.getDepartureCityId() == null) {
                    throw new RuntimeException("行程[" + (i + 1) + "]出发城市不能为空");
                }
                if (trip.getArrivalCityId() == null) {
                    throw new RuntimeException("行程[" + (i + 1) + "]到达城市不能为空");
                }
                if (!StringUtils.hasText(trip.getDepartureDate())) {
                    throw new RuntimeException("行程[" + (i + 1) + "]出发日期不能为空");
                }
                if (!StringUtils.hasText(trip.getArrivalDate())) {
                    throw new RuntimeException("行程[" + (i + 1) + "]到达日期不能为空");
                }
                // 校验出发城市不等于到达城市
                if (trip.getDepartureCityId() != null && trip.getArrivalCityId() != null
                        && trip.getDepartureCityId().equals(trip.getArrivalCityId())) {
                    throw new RuntimeException("行程[" + (i + 1) + "]出发城市和到达城市不能相同");
                }
            }
            // 校验行程日期不重复
            validateTripDateOverlap(dto.getTrips());
        }
    }

    /**
     * 校验业务类型是否为叶子节点
     */
    private void validateBusinessTypeLeafNode(Long businessTypeId) {
        LambdaQueryWrapper<BusinessType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusinessType::getParentId, businessTypeId);
        Long childCount = businessTypeMapper.selectCount(wrapper);
        if (childCount > 0) {
            throw new RuntimeException("业务类型必须选择叶子节点");
        }
    }

    /**
     * 校验行程日期是否有重复
     */
    private void validateTripDateOverlap(List<TripSaveDTO> trips) {
        for (int i = 0; i < trips.size(); i++) {
            TripSaveDTO tripI = trips.get(i);
            if (!StringUtils.hasText(tripI.getDepartureDate()) || !StringUtils.hasText(tripI.getArrivalDate())) {
                continue;
            }
            LocalDate startI = LocalDate.parse(tripI.getDepartureDate());
            LocalDate endI = LocalDate.parse(tripI.getArrivalDate());

            for (int j = i + 1; j < trips.size(); j++) {
                TripSaveDTO tripJ = trips.get(j);
                if (!StringUtils.hasText(tripJ.getDepartureDate()) || !StringUtils.hasText(tripJ.getArrivalDate())) {
                    continue;
                }
                LocalDate startJ = LocalDate.parse(tripJ.getDepartureDate());
                LocalDate endJ = LocalDate.parse(tripJ.getArrivalDate());

                // 检查日期范围是否有重叠
                if (!startI.isAfter(endJ) && !startJ.isAfter(endI)) {
                    // 同一出行人的行程日期不能重叠
                    if (tripI.getTravelerId() != null && tripI.getTravelerId().equals(tripJ.getTravelerId())) {
                        throw new RuntimeException("出行人的行程日期存在重叠，请检查行程[" + (i + 1) + "]和行程[" + (j + 1) + "]");
                    }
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
            case 1:
                return MEAL_STANDARD_FIRST;
            case 2:
                return MEAL_STANDARD_SECOND;
            case 3:
                return MEAL_STANDARD_THIRD;
            default:
                return BigDecimal.ZERO;
        }
    }

    /**
     * 构建业务类型完整路径（如：员工差旅活动 > 境内出差 > 项目出差）
     */
    private String buildBusinessTypeFullPath(BusinessType leaf) {
        if (leaf == null) {
            return "";
        }
        StringBuilder path = new StringBuilder(leaf.getTypeName());
        Long parentId = leaf.getParentId();
        while (parentId != null && parentId > 0) {
            BusinessType parent = businessTypeMapper.selectById(parentId);
            if (parent == null) {
                break;
            }
            path.insert(0, parent.getTypeName() + " > ");
            parentId = parent.getParentId();
        }
        return path.toString();
    }
}
