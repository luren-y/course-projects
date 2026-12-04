package com.wedding.service;

import java.util.Map;

/**
 * 备婚问答会话编排服务(记忆 + 多轮上下文)
 */
public interface ChatService {

    /**
     * 处理一轮问答:
     * 1. 确保会话存在(无 sessionId 自动创建,有则校验归属)
     * 2. 持久化用户消息,首条时自动生成会话标题
     * 3. 取最近历史作为上下文,调用 AI(Agent/降级)
     * 4. 持久化 AI 回答
     *
     * @return {sessionId, answer, fallback}
     */
    Map<String, Object> chat(Long userId, String question, Long sessionId);
}
