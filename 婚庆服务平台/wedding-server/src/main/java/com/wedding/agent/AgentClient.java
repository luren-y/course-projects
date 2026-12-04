package com.wedding.agent;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.wedding.agent.dto.ChatRequest;
import com.wedding.agent.dto.ChatResponse;
import com.wedding.agent.dto.RecommendRequest;
import com.wedding.agent.dto.RecommendResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * AI Agent HTTP 调用客户端
 *
 * <p>职责:
 * <ol>
 *   <li>携带共享密钥 X-Agent-Token 调用 Python Agent</li>
 *   <li>超时控制(默认3秒)</li>
 *   <li>返回结构校验(JSON解析失败重试1次)</li>
 *   <li>过滤幻觉ID(不在候选集合中的ID剔除)</li>
 * </ol>
 *
 * <p>所有失败均抛出 {@link AgentException},由调用方(Service层)触发降级。
 */
@Slf4j
@Component
public class AgentClient {

    @Value("${agent.base-url}")
    private String baseUrl;

    @Value("${agent.token}")
    private String token;

    @Value("${agent.timeout:3000}")
    private long timeout;

    private static final String RECOMMEND_PATH = "/api/agent/recommend";
    private static final String CHAT_PATH = "/api/agent/knowledge_chat";

    /**
     * 调用套餐推荐接口(内部含1次重试)
     *
     * @param request      推荐请求
     * @param validIds     候选套餐ID集合(用于过滤幻觉ID)
     * @return 校验通过的响应;失败抛 AgentException
     */
    public RecommendResponse recommend(RecommendRequest request, Set<Long> validIds) {
        String body = JSONUtil.toJsonStr(request);
        String resp = doPost(RECOMMEND_PATH, body);
        // 校验1:JSON解析与结构
        RecommendResponse parsed = parseOrThrow(resp);
        // 校验2:过滤幻觉ID
        List<Long> ids = parsed.getRecommendIds();
        if (ids != null && !ids.isEmpty() && validIds != null) {
            Set<Long> valid = new HashSet<>(validIds);
            ids.removeIf(id -> !valid.contains(id));
        }
        parsed.setRecommendIds(ids);
        return parsed;
    }

    /**
     * 调用备婚问答接口(内部含1次重试)
     */
    public ChatResponse knowledgeChat(ChatRequest request) {
        String body = JSONUtil.toJsonStr(request);
        String resp = doPost(CHAT_PATH, body);
        try {
            ChatResponse parsed = JSONUtil.toBean(resp, ChatResponse.class);
            if (parsed == null || StrUtil.isBlank(parsed.getAnswer())) {
                throw new AgentException("Agent返回answer为空");
            }
            return parsed;
        } catch (AgentException e) {
            throw e;
        } catch (Exception e) {
            throw new AgentException("Agent响应JSON解析失败: " + e.getMessage(), e);
        }
    }

    /** POST 请求,失败重试1次 */
    private String doPost(String path, String body) {
        String url = baseUrl + path;
        try {
            return doPostOnce(url, body);
        } catch (Exception e) {
            log.warn("Agent调用失败,重试1次: url={}, error={}", url, e.getMessage());
            try {
                return doPostOnce(url, body);
            } catch (Exception e2) {
                throw new AgentException("Agent调用失败: " + e2.getMessage(), e2);
            }
        }
    }

    private String doPostOnce(String url, String body) {
        try (HttpResponse resp = HttpRequest.post(url)
                .header("X-Agent-Token", token)
                .header("Content-Type", "application/json")
                .body(body)
                .timeout((int) timeout)
                .execute()) {
            int status = resp.getStatus();
            if (status >= 500) {
                throw new AgentException("Agent返回HTTP " + status);
            }
            return resp.body();
        } catch (AgentException e) {
            throw e;
        } catch (Exception e) {
            // 连接超时/拒绝等
            throw new AgentException("Agent连接失败: " + e.getMessage(), e);
        }
    }

    private RecommendResponse parseOrThrow(String resp) {
        try {
            RecommendResponse parsed = JSONUtil.toBean(resp, RecommendResponse.class);
            if (parsed == null || parsed.getRecommendIds() == null) {
                throw new AgentException("Agent返回结构不完整");
            }
            return parsed;
        } catch (AgentException e) {
            throw e;
        } catch (Exception e) {
            throw new AgentException("Agent响应JSON解析失败: " + e.getMessage(), e);
        }
    }
}
