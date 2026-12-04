package com.wedding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wedding.entity.ChatSession;

import java.util.List;

/**
 * 备婚问答会话服务
 */
public interface ChatSessionService extends IService<ChatSession> {

    /** 创建新会话(标题"新会话") */
    ChatSession createSession(Long userId);

    /** 我的会话列表(按最近对话倒序) */
    List<ChatSession> listByUser(Long userId);

    /** 获取会话并校验归属,不存在抛异常 */
    ChatSession getOwned(Long userId, Long sessionId);

    /** 删除会话(软删除) */
    void deleteSession(Long userId, Long sessionId);

    /** 首条消息时自动设标题(问题前20字) */
    void updateTitleIfDefault(ChatSession session, String question);
}
