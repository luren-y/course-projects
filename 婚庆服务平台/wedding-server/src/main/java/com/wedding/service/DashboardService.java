package com.wedding.service;

import com.wedding.vo.DashboardVO;

/**
 * 数据看板服务
 */
public interface DashboardService {

    /** 看板统计(数字卡片+近7天趋势) */
    DashboardVO stats();
}
