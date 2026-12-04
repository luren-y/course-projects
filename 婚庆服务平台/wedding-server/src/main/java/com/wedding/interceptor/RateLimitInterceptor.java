package com.wedding.interceptor;

import cn.dev33.satoken.stp.StpUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI 接口限流拦截器
 *
 * <p>维度:登录用户;阈值:每分钟 10 次;实现:内存滑动窗口(单机演示)。
 * 超限返回 HTTP 200 + code=429,提示稍后再试。
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final int MAX_CALLS_PER_MINUTE = 10;
    private static final long WINDOW_MS = 60_000L;

    private final ConcurrentHashMap<String, Deque<Long>> callRecords = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String key;
        try {
            key = "ai:" + StpUtil.getLoginIdAsLong();
        } catch (Exception e) {
            // 未登录,交给 Sa-Token 拦截处理
            return true;
        }

        long now = System.currentTimeMillis();
        Deque<Long> deque = callRecords.computeIfAbsent(key, k -> new ArrayDeque<>());
        boolean allowed;
        synchronized (deque) {
            while (!deque.isEmpty() && now - deque.peekFirst() > WINDOW_MS) {
                deque.pollFirst();
            }
            if (deque.size() >= MAX_CALLS_PER_MINUTE) {
                allowed = false;
            } else {
                deque.addLast(now);
                allowed = true;
            }
        }
        if (!allowed) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":429,\"msg\":\"请求过于频繁,请稍后再试\"}");
            return false;
        }
        return true;
    }
}
