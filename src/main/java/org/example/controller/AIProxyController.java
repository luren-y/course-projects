package org.example.controller;

import org.example.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/ai")
public class AIProxyController {

    @Autowired
    private AIService aiService;


    // 显示AI页面
    @RequestMapping("/ai.do")
    public String showAIPage() {
        return "AI";
    }

    @PostMapping("/chat")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> chatWithAI(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        try {
            String message = (String) request.get("message");
            if (message == null || message.trim().isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("reply", "消息不能为空");
                errorResponse.put("success", false);
                return ResponseEntity.badRequest().body(errorResponse);
            }

            // 获取会话ID
            String sessionId = getSessionId(httpRequest);

            // 获取上下文信息
            Map<String, Object> context = (Map<String, Object>) request.get("context");

            // 调用支持上下文的AI服务
            String aiResponse = aiService.callAIModel(message, context);

            // 获取更新后的上下文信息
            Map<String, Object> updatedContext = aiService.getSessionContext(sessionId);

            Map<String, Object> response = new HashMap<>();
            response.put("reply", aiResponse);
            response.put("success", true);
            response.put("sessionId", sessionId);
            response.put("context", updatedContext);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("reply", "AI服务调用失败: " + e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * 获取系统可用功能列表
     */
    @GetMapping("/functions")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAvailableFunctions() {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("functions", aiService.getAvailableFunctions());
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取功能列表失败: " + e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    //    获取之前的会话上下文
    @GetMapping("/context")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getContext(HttpServletRequest httpRequest) {
        try {
            String sessionId = getSessionId(httpRequest);
            Map<String, Object> context = aiService.getSessionContext(sessionId);

            Map<String, Object> response = new HashMap<>();
            response.put("context", context);
            response.put("sessionId", sessionId);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取上下文失败: " + e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * 清空会话上下文
     */
    @PostMapping("/clear")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> clearContext(HttpServletRequest httpRequest) {
        try {
            String sessionId = getSessionId(httpRequest);
            aiService.clearSessionContext(sessionId);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "会话上下文已清空");
            response.put("sessionId", sessionId);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "清空上下文失败: " + e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> healthCheck() {
        try {
            Map<String, Object> health = new HashMap<>();
            health.put("status", "UP");
            health.put("service", "AI Proxy Controller");
            health.put("timestamp", System.currentTimeMillis());
            health.put("success", true);
            return ResponseEntity.ok(health);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "DOWN");
            errorResponse.put("error", e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.status(503).body(errorResponse);
        }
    }

    /**
     * 获取会话ID
     * 在实际应用中，可以从JWT token、session或请求头中获取
     */
    private String getSessionId(HttpServletRequest request) {
        // 方法1: 从请求头获取
        String sessionId = request.getHeader("X-Session-Id");
        if (sessionId != null && !sessionId.trim().isEmpty()) {
            return sessionId;
        }

        // 方法2: 从session获取
        String jsessionId = request.getSession().getId();
        if (jsessionId != null) {
            return "session-" + jsessionId;
        }

        // 方法3: 从请求参数获取（用于测试）
        String paramSessionId = request.getParameter("sessionId");
        if (paramSessionId != null && !paramSessionId.trim().isEmpty()) {
            return paramSessionId;
        }

        // 方法4: 生成基于IP和时间的会话ID（兜底方案）
        String clientIP = getClientIP(request);
        return "ip-" + clientIP + "-" + System.currentTimeMillis();
    }


//      获取客户端IP地址

    private String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}