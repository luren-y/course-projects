package com.wedding.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wedding.common.BusinessException;
import com.wedding.entity.ChatSession;
import com.wedding.mapper.ChatSessionMapper;
import com.wedding.service.ChatSessionService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 备婚问答会话服务实现
 */
@Service
public class ChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession>
        implements ChatSessionService {

    private static final String DEFAULT_TITLE = "新会话";
    private static final int TITLE_LEN = 20;

    @Override
    public ChatSession createSession(Long userId) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setTitle(DEFAULT_TITLE);
        save(session);
        return session;
    }

    @Override
    public List<ChatSession> listByUser(Long userId) {
        return list(new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getUserId, userId)
                .orderByDesc(ChatSession::getUpdateTime));
    }

    @Override
    public ChatSession getOwned(Long userId, Long sessionId) {
        ChatSession session = getById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new BusinessException("会话不存在");
        }
        return session;
    }

    @Override
    public void deleteSession(Long userId, Long sessionId) {
        ChatSession session = getOwned(userId, sessionId);
        removeById(session.getId());
    }

    @Override
    public void updateTitleIfDefault(ChatSession session, String question) {
        if (DEFAULT_TITLE.equals(session.getTitle()) && StrUtil.isNotBlank(question)) {
            String title = question.trim();
            if (title.length() > TITLE_LEN) {
                title = title.substring(0, TITLE_LEN);
            }
            session.setTitle(title);
            updateById(session);
        }
    }
}
