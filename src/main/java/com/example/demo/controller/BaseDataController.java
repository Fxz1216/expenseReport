package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.service.BaseDataService;
import com.example.demo.vo.BusinessTypeVO;
import com.example.demo.vo.CityVO;
import com.example.demo.vo.CompanyVO;
import com.example.demo.vo.DepartmentVO;
import com.example.demo.vo.EmployeeVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/travel/base")
public class BaseDataController {
    @Resource
    private BaseDataService baseDataService;

    /**
     * 公司下拉
     * GET /api/travel/base/company?keyword=xxx
     */
    @GetMapping("/company")
    public Result<List<CompanyVO>> getCompanyList(
            @RequestParam(required = false) String keyword) {
        List<CompanyVO> data = baseDataService.getCompanyList(keyword);
        return Result.success(data);
    }

    /**
     * 部门下拉
     * GET /api/travel/base/department?keyword=xxx
     */
    @GetMapping("/department")
    public Result<List<DepartmentVO>> getDepartmentList(
            @RequestParam(required = false) String keyword) {
        List<DepartmentVO> data = baseDataService.getDepartmentList(keyword);
        return Result.success(data);
    }

    /**
     * 员工下拉
     * GET /api/travel/base/employee?departmentId=xxx&keyword=xxx
     */
    @GetMapping("/employee")
    public Result<List<EmployeeVO>> getEmployeeList(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String keyword) {
        List<EmployeeVO> data = baseDataService.getEmployeeList(departmentId, keyword);
        return Result.success(data);
    }

    /**
     * 城市下拉
     * GET /api/travel/base/city?keyword=xxx
     */
    @GetMapping("/city")
    public Result<List<CityVO>> getCityList(
            @RequestParam(required = false) String keyword) {
        List<CityVO> data = baseDataService.getCityList(keyword);
        return Result.success(data);
    }

    /**
     * 业务类型树形下拉
     * GET /api/travel/base/businessType/tree
     */
    @GetMapping("/businessType/tree")
    public Result<List<BusinessTypeVO>> getBusinessTypeTree() {
        List<BusinessTypeVO> data = baseDataService.getBusinessTypeTree();
        return Result.success(data);
    }
}
