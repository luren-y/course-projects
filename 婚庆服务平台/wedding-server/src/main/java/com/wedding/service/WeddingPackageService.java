package com.wedding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wedding.common.PageResult;
import com.wedding.entity.WeddingPackage;

import java.math.BigDecimal;
import java.util.List;

/**
 * 婚庆套餐服务
 */
public interface WeddingPackageService extends IService<WeddingPackage> {

    /** 前台套餐分页(仅上架,支持名称模糊搜索) */
    PageResult<WeddingPackage> frontPage(long page, long size, String keyword);

    /** 前台套餐详情(浏览量+1) */
    WeddingPackage frontDetail(Long id);

    /** 热门套餐TopN(按hot降序) */
    List<WeddingPackage> hotTop(int n);

    /** 后台套餐分页(含下架) */
    PageResult<WeddingPackage> adminPage(long page, long size, String keyword);

    /** 上下架 */
    void changeStatus(Long id, Integer status);

    /** 刷新热度(定时任务):hot = view_count*0.4 + 预约数*0.6 */
    void refreshHot();

    /** AI推荐候选预过滤(上架 + 人数区间粗筛) */
    List<WeddingPackage> filterCandidates(BigDecimal budget, Integer guestCount);
}
