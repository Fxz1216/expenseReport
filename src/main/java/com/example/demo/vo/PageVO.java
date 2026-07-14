package com.example.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 通用分页响应VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageVO<T> {
    /** 总记录数 */
    private long total;
    /** 当前页数据列表 */
    private List<T> list;
}
