package com.wedding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wedding.entity.SysBanner;

import java.util.List;

/**
 * 轮播图服务
 */
public interface SysBannerService extends IService<SysBanner> {

    /** 前台轮播列表(仅上架,按sort排序) */
    List<SysBanner> frontList();

    /** 上下架 */
    void changeStatus(Long id, Integer status);
}
