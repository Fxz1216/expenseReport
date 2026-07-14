package com.example.demo.service.impl;

import com.example.demo.entity.BusinessType;
import com.example.demo.entity.City;
import com.example.demo.entity.Company;
import com.example.demo.entity.Department;
import com.example.demo.entity.Employee;
import com.example.demo.mapper.BusinessTypeMapper;
import com.example.demo.mapper.CityMapper;
import com.example.demo.mapper.CompanyMapper;
import com.example.demo.mapper.DepartmentMapper;
import com.example.demo.mapper.EmployeeMapper;
import com.example.demo.service.BaseDataService;
import com.example.demo.vo.BusinessTypeVO;
import com.example.demo.vo.CityVO;
import com.example.demo.vo.CompanyVO;
import com.example.demo.vo.DepartmentVO;
import com.example.demo.vo.EmployeeVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BaseDataServiceImpl implements BaseDataService {
    @Resource
    private CompanyMapper companyMapper;
    @Resource
    private DepartmentMapper departmentMapper;
    @Resource
    private EmployeeMapper employeeMapper;
    @Resource
    private CityMapper cityMapper;
    @Resource
    private BusinessTypeMapper businessTypeMapper;

    @Override
    public List<CompanyVO> getCompanyList(String keyword) {
        List<Company> companyList = companyMapper.selectListByKeyword(keyword);
        return companyList.stream()
                .map(this::convertCompanyToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<DepartmentVO> getDepartmentList(String keyword) {
        List<Department> departmentList = departmentMapper.selectListByKeyword(keyword);
        return departmentList.stream()
                .map(this::convertDeptToVO)
                .collect(Collectors.toList());
    }

    private CompanyVO convertCompanyToVO(Company company) {
        CompanyVO vo = new CompanyVO();
        vo.setId(company.getId());
        vo.setName(company.getCompanyName());
        vo.setCode(company.getCompanyCode());
        return vo;
    }

    @Override
    public List<EmployeeVO> getEmployeeList(Long departmentId, String keyword) {
        List<Employee> employeeList = employeeMapper.selectListByDeptAndKeyword(departmentId, keyword);
        return employeeList.stream()
                .map(this::convertEmployeeToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CityVO> getCityList(String keyword) {
        List<City> cityList = cityMapper.selectListByKeyword(keyword);
        return cityList.stream()
                .map(this::convertCityToVO)
                .collect(Collectors.toList());
    }

    private DepartmentVO convertDeptToVO(Department department) {
        DepartmentVO vo = new DepartmentVO();
        vo.setId(department.getId());
        vo.setName(department.getDepartmentName());
        vo.setCode(department.getDepartmentCode());
        return vo;
    }

    private EmployeeVO convertEmployeeToVO(Employee employee) {
        EmployeeVO vo = new EmployeeVO();
        vo.setId(employee.getId());
        vo.setName(employee.getEmployeeName());
        vo.setCode(employee.getEmployeeCode());
        vo.setDepartmentId(employee.getDepartmentId());
        return vo;
    }

    private CityVO convertCityToVO(City city) {
        CityVO vo = new CityVO();
        vo.setId(city.getId());
        vo.setName(city.getCityName());
        vo.setCityType(city.getCityType());
        return vo;
    }

    @Override
    public List<BusinessTypeVO> getBusinessTypeTree() {
        List<BusinessType> allTypes = businessTypeMapper.selectAllActive();
        // 按 parentId 分组
        Map<Long, List<BusinessType>> parentMap = allTypes.stream()
                .collect(Collectors.groupingBy(BusinessType::getParentId));
        // 构建顶级节点（parentId = 0）
        List<BusinessType> topTypes = parentMap.getOrDefault(0L, new ArrayList<>());
        return topTypes.stream()
                .map(type -> buildTree(type, parentMap))
                .collect(Collectors.toList());
    }

    private BusinessTypeVO buildTree(BusinessType type, Map<Long, List<BusinessType>> parentMap) {
        BusinessTypeVO vo = new BusinessTypeVO();
        vo.setId(type.getId());
        vo.setName(type.getTypeName());
        List<BusinessType> children = parentMap.getOrDefault(type.getId(), new ArrayList<>());
        if (children.isEmpty()) {
            vo.setLeaf(true);
            vo.setChildren(null);
        } else {
            vo.setLeaf(false);
            vo.setChildren(children.stream()
                    .map(child -> buildTree(child, parentMap))
                    .collect(Collectors.toList()));
        }
        return vo;
    }
}
