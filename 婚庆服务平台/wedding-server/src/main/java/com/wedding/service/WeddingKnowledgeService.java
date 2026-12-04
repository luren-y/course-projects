package com.wedding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wedding.common.PageResult;
import com.wedding.entity.WeddingKnowledge;

import java.util.List;

/**
 * 备婚知识库服务
 */
public interface WeddingKnowledgeService extends IService<WeddingKnowledge> {

    /** 后台分页 */
    PageResult<WeddingKnowledge> adminPage(long page, long size, String keyword);

    /** 启用/禁用 */
    void changeStatus(Long id, Integer status);

    /** 关键词检索(多关键词OR模糊匹配,按命中数排序),返回TopN */
    List<WeddingKnowledge> searchTop(String question, int topN);
}
