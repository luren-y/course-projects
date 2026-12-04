package com.wedding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wedding.agent.dto.ChatRequest.HistoryItem;
import com.wedding.entity.ChatMessage;

import java.util.List;

/**
 * 备婚问答消息服务
 */
public interface ChatMessageService extends IService<ChatMessage> {

    int ROLE_USER = 0;
    int ROLE_AI = 1;

    /** 追加一条消息 */
    ChatMessage append(Long sessionId, Integer role, String content);

    /** 追加一条消息(携带套餐卡片JSON,可选) */
    ChatMessage append(Long sessionId, Integer role, String content, String packagesJson);

    /** 会话消息列表(按时间正序) */
    List<ChatMessage> listBySession(Long sessionId);

    /**
     * 构造发给 Agent 的历史上下文(当前提问之前的最近 N 条)
     */
    List<HistoryItem> historyForAgent(Long sessionId, int limit);

    /**
     * 会话最近一条 AI 消息中套餐卡片的 id 顺序(用于"套餐一/第一个"指代)
     */
    List<Long> recentPackageIds(Long sessionId);
}
