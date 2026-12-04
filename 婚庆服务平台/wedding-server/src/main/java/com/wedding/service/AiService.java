package com.wedding.service;

import com.wedding.agent.dto.ChatRequest.HistoryItem;
import com.wedding.dto.AiRecommendDTO;
import com.wedding.vo.RecommendVO;

import java.util.List;
import java.util.Map;

/**
 * AI 智能服务(推荐+问答,含降级)
 */
public interface AiService {

    /**
     * AI 套餐推荐
     * <p>优先调 Agent,异常自动降级为规则算法</p>
     */
    RecommendVO recommend(AiRecommendDTO dto);

    /**
     * 备婚问答(支持多轮上下文与套餐卡片指代)
     *
     * @param question         用户当前问题
     * @param history          历史对话(role: user/assistant)
     * @param recentPackageIds 会话最近一轮推送的套餐卡片id顺序(用于"套餐一/第一个"等指代)
     * @return {answer, fallback, packages}
     */
    Map<String, Object> chat(String question, List<HistoryItem> history, List<Long> recentPackageIds);
}
