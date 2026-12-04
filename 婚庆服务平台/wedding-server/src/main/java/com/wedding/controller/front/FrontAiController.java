package com.wedding.controller.front;

import cn.dev33.satoken.stp.StpUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wedding.common.Result;
import com.wedding.dto.AiChatDTO;
import com.wedding.dto.AiRecommendDTO;
import com.wedding.service.ChatService;
import com.wedding.service.AiService;
import com.wedding.vo.RecommendVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import javax.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 前台-AI 智能模块
 *
 * <p>流式接口 /chat/stream 协议(NDJSON,每行一个JSON):
 * {"type":"text","v":"内容块"}        文本块(打字机)
 * {"type":"packages","v":[{...}]}     套餐卡片(可选)
 * {"type":"end"}                       结束
 */
@Api(tags = "前台-AI智能模块")
@RestController
@RequestMapping("/api/front/ai")
public class FrontAiController {

    @Autowired
    private AiService aiService;

    @Autowired
    private ChatService chatService;

    private static final ObjectMapper JSON = new ObjectMapper();

    @ApiOperation("AI 智能套餐推荐(异常自动降级规则算法)")
    @PostMapping("/recommend")
    public Result<RecommendVO> recommend(@RequestBody @Valid AiRecommendDTO dto) {
        return Result.ok(aiService.recommend(dto));
    }

    @ApiOperation("备婚问答(会话记忆+多轮上下文,非流式;含packages卡片)")
    @PostMapping("/chat")
    public Result<Map<String, Object>> chat(@RequestBody @Valid AiChatDTO dto) {
        Map<String, Object> data = chatService.chat(
                StpUtil.getLoginIdAsLong(), dto.getQuestion(), dto.getSessionId());
        return Result.ok(data);
    }

    @ApiOperation("备婚问答-流式输出(NDJSON:文本块+套餐卡片+结束)")
    @PostMapping("/chat/stream")
    public ResponseEntity<StreamingResponseBody> chatStream(@RequestBody @Valid AiChatDTO dto) {
        long userId = StpUtil.getLoginIdAsLong();
        StreamingResponseBody body = out -> {
            Map<String, Object> result = chatService.chat(userId, dto.getQuestion(), dto.getSessionId());
            String answer = result.get("answer") == null ? "" : result.get("answer").toString();
            // 1) 文本逐字块(打字机)
            int chunkSize = 5;
            for (int i = 0; i < answer.length(); i += chunkSize) {
                int end = Math.min(i + chunkSize, answer.length());
                Map<String, Object> ev = new HashMap<>();
                ev.put("type", "text");
                ev.put("v", answer.substring(i, end));
                out.write((JSON.writeValueAsString(ev) + "\n").getBytes(StandardCharsets.UTF_8));
                out.flush();
                try {
                    Thread.sleep(20);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            // 2) 套餐卡片事件(若有)
            Object pkgs = result.get("packages");
            if (pkgs instanceof List && !((List<?>) pkgs).isEmpty()) {
                Map<String, Object> ev = new HashMap<>();
                ev.put("type", "packages");
                ev.put("v", pkgs);
                out.write((JSON.writeValueAsString(ev) + "\n").getBytes(StandardCharsets.UTF_8));
                out.flush();
            }
            // 3) 结束事件
            Map<String, Object> end = new HashMap<>();
            end.put("type", "end");
            out.write((JSON.writeValueAsString(end) + "\n").getBytes(StandardCharsets.UTF_8));
            out.flush();
        };
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/x-ndjson;charset=UTF-8"))
                .header("Cache-Control", "no-cache")
                .header("X-Session-Id", String.valueOf(dto.getSessionId() == null ? -1 : dto.getSessionId()))
                .body(body);
    }
}
