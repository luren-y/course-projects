package com.wedding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wedding.common.PageResult;
import com.wedding.entity.WeddingCollect;
import com.wedding.vo.CollectVO;

/**
 * 收藏服务
 */
public interface WeddingCollectService extends IService<WeddingCollect> {

    /** 收藏 */
    void collect(Long userId, Integer collectType, Long targetId);

    /** 取消收藏 */
    void uncollect(Long userId, Integer collectType, Long targetId);

    /** 我的收藏分页(按类型) */
    PageResult<CollectVO> myCollects(Long userId, Integer collectType, long page, long size);

    /** 是否已收藏 */
    boolean isCollected(Long userId, Integer collectType, Long targetId);
}
