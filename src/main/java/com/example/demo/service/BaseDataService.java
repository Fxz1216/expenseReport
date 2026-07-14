package com.example.demo.service;

import com.example.demo.vo.BusinessTypeVO;
import com.example.demo.vo.CityVO;
import com.example.demo.vo.CompanyVO;
import com.example.demo.vo.DepartmentVO;
import com.example.demo.vo.EmployeeVO;

import java.util.List;

public interface BaseDataService {

    /**
     * 获取公司下拉列表
     * @param keyword 公司名称模糊搜索关键词，可为null
     * @return 公司下拉选项列表
     */
    List<CompanyVO> getCompanyList(String keyword);

    /**
     * 获取部门下拉列表
     * @param keyword 部门名称模糊搜索关键词，可为null
     * @return 部门下拉选项列表
     */
    List<DepartmentVO> getDepartmentList(String keyword);

    /**
     * 获取员工下拉列表
     * @param departmentId 部门ID，可为null（不按部门筛选）
     * @param keyword 员工姓名或工号模糊搜索关键词，可为null
     * @return 员工下拉选项列表
     */
    List<EmployeeVO> getEmployeeList(Long departmentId, String keyword);

    /**
     * 获取城市下拉列表
     * @param keyword 城市名称模糊搜索关键词，可为null
     * @return 城市下拉选项列表
     */
    List<CityVO> getCityList(String keyword);

    /**
     * 获取业务类型树形结构
     * @return 业务类型树形列表（三级递归结构）
     */
    List<BusinessTypeVO> getBusinessTypeTree();
}
