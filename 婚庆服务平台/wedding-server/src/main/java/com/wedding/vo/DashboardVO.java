package com.wedding.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 数据看板统计
 */
@Data
public class DashboardVO {

    /** 总注册用户数 */
    private Long totalUser;
    /** 套餐总数 */
    private Long totalPackage;
    /** 上架套餐数 */
    private Long onShelfPackage;
    /** 预约总数量 */
    private Long totalBook;
    /** 今日新增预约 */
    private Long todayBook;

    /** 近7天预约趋势 [{date: "2024-01-01", count: 5}] */
    private List<Map<String, Object>> trend;
}
