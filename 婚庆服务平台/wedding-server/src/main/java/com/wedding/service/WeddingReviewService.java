package com.wedding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wedding.common.PageResult;
import com.wedding.entity.WeddingReview;
import com.wedding.vo.ReviewVO;

import java.util.Map;

/**
 * 套餐评价服务
 */
public interface WeddingReviewService extends IService<WeddingReview> {

    /**
     * 发表评价
     * 校验:套餐存在;该用户对该套餐有「已完成」订单;同套餐未评价过
     */
    void submit(Long userId, Long packageId, Integer rating, String content);

    /** 套餐评价分页(按时间倒序,含用户名) */
    PageResult<ReviewVO> pageByPackage(Long packageId, long page, long size);

    /** 套餐评分统计 {avg, total} */
    Map<String, Object> stats(Long packageId);

    /**
     * 检查当前用户对某套餐的评价资格
     *
     * @return {canReview, reviewed, hasFinishedOrder}
     */
    Map<String, Object> check(Long userId, Long packageId);
}
