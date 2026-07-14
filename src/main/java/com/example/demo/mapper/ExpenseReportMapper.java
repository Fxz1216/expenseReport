package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.dto.ExpenseReportQueryDTO;
import com.example.demo.entity.ExpenseReport;
import com.example.demo.vo.ExpenseReportVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ExpenseReportMapper extends BaseMapper<ExpenseReport> {

    /**
     * 查询指定日期前缀的最大单号序号
     * @param datePrefix 单号日期前缀，如 "BX20260515"
     * @return 当日最大序号，无记录返回0
     */
    Integer selectMaxSeqByDatePrefix(@Param("datePrefix") String datePrefix);

    /**
     * 多条件组合查询报销单列表（分页）
     * @param query 查询条件
     * @return 报销单列表
     */
    List<ExpenseReportVO> selectReportList(@Param("query") ExpenseReportQueryDTO query);

    /**
     * 多条件组合查询报销单总数
     * @param query 查询条件
     * @return 记录总数
     */
    int selectReportCount(@Param("query") ExpenseReportQueryDTO query);
}
