package com.wedding.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wedding.agent.dto.ChatRequest.HistoryItem;
import com.wedding.entity.ChatMessage;
import com.wedding.mapper.ChatMessageMapper;
import com.wedding.service.ChatMessageService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 备婚问答消息服务实现
 */
@Service
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage>
        implements ChatMessageService {

    @Override
    public ChatMessage append(Long sessionId, Integer role, String content) {
        return append(sessionId, role, content, null);
    }

    @Override
    public ChatMessage append(Long sessionId, Integer role, String content, String packagesJson) {
        ChatMessage msg = new ChatMessage();
        msg.setSessionId(sessionId);
        msg.setRole(role);
        msg.setContent(content);
        msg.setPackages(packagesJson);
        save(msg);
        return msg;
    }

    @Override
    public List<ChatMessage> listBySession(Long sessionId) {
        return list(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId)
                .orderByAsc(ChatMessage::getCreateTime)
                .orderByAsc(ChatMessage::getId));
    }

    @Override
    public List<HistoryItem> historyForAgent(Long sessionId, int limit) {
        List<ChatMessage> msgs = list(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId)
                .orderByDesc(ChatMessage::getId)
                .last("limit " + Math.max(limit, 1)));
        // 倒序取回后翻转为正序
        List<ChatMessage> recent = msgs.stream().sorted((a, b) ->
                Long.compare(a.getId(), b.getId())).collect(Collectors.toList());
        return recent.stream().map(m -> {
            HistoryItem item = new HistoryItem();
            item.setRole(m.getRole() == ROLE_USER ? "user" : "assistant");
            item.setContent(m.getContent());
            return item;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Long> recentPackageIds(Long sessionId) {
        // 取会话内出现过的最全的套餐卡片列表(用户看到的"全店列表"视图,
        // 用于"套餐一/第二个"等序号指代;避免被最近一条单卡推荐覆盖)
        List<ChatMessage> withPkgs = list(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId)
                .eq(ChatMessage::getRole, ROLE_AI)
                .isNotNull(ChatMessage::getPackages)
                .ne(ChatMessage::getPackages, "")
                .orderByDesc(ChatMessage::getId));
        List<Long> best = java.util.Collections.emptyList();
        for (ChatMessage m : withPkgs) {
            List<Long> ids = parseIds(m.getPackages());
            if (ids.size() > best.size()) {
                best = ids;
            }
        }
        return best;
    }

    private List<Long> parseIds(String packagesJson) {
        if (packagesJson == null || packagesJson.isBlank()) {
            return java.util.Collections.emptyList();
        }
        try {
            cn.hutool.json.JSONArray arr = cn.hutool.json.JSONUtil.parseArray(packagesJson);
            List<Long> ids = new java.util.ArrayList<>();
            for (Object o : arr) {
                cn.hutool.json.JSONObject obj = (cn.hutool.json.JSONObject) o;
                Long id = obj.getLong("packageId");
                if (id != null) {
                    ids.add(id);
                }
            }
            return ids;
        } catch (Exception e) {
            return java.util.Collections.emptyList();
        }
    }
}
