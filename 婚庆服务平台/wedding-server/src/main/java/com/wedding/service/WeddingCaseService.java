package com.wedding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wedding.common.PageResult;
import com.wedding.entity.WeddingCase;

/**
 * 婚礼案例服务
 */
public interface WeddingCaseService extends IService<WeddingCase> {

    /** 前台案例分页(仅已发布) */
    PageResult<WeddingCase> frontPage(long page, long size);

    /** 后台案例分页(含未发布) */
    PageResult<WeddingCase> adminPage(long page, long size, String keyword);

    /** 发布/取消发布 */
    void changeStatus(Long id, Integer status);
}
