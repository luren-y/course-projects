package com.wedding.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wedding.common.Constants;
import com.wedding.entity.WeddingPackage;
import com.wedding.service.DashboardService;
import com.wedding.service.SysUserService;
import com.wedding.service.WeddingBookService;
import com.wedding.service.WeddingPackageService;
import com.wedding.vo.DashboardVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 数据看板服务实现
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private SysUserService userService;

    @Autowired
    private WeddingPackageService packageService;

    @Autowired
    private WeddingBookService bookService;

    @Override
    public DashboardVO stats() {
        DashboardVO vo = new DashboardVO();
        vo.setTotalUser(userService.count());
        vo.setTotalPackage(packageService.count());
        vo.setOnShelfPackage(packageService.count(new LambdaQueryWrapper<WeddingPackage>()
                .eq(WeddingPackage::getStatus, Constants.STATUS_ENABLED)));
        vo.setTotalBook(bookService.count());
        vo.setTodayBook(bookService.countToday());
        vo.setTrend(bookService.trend7());
        return vo;
    }
}
