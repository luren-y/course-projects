package com.wedding.controller.front;

import cn.dev33.satoken.stp.StpUtil;
import com.wedding.common.Result;
import com.wedding.entity.ChatMessage;
import com.wedding.entity.ChatSession;
import com.wedding.service.ChatMessageService;
import com.wedding.service.ChatSessionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 前台-备婚问答会话管理
 */
@Api(tags = "前台-问答会话管理")
@RestController
@RequestMapping("/api/front/chat")
public class FrontChatController {

    @Autowired
    private ChatSessionService sessionService;

    @Autowired
    private ChatMessageService messageService;

    @ApiOperation("我的会话列表(按最近对话倒序)")
    @GetMapping("/session/list")
    public Result<List<ChatSession>> sessionList() {
        return Result.ok(sessionService.listByUser(StpUtil.getLoginIdAsLong()));
    }

    @ApiOperation("新建会话")
    @PostMapping("/session")
    public Result<Map<String, Object>> createSession() {
        ChatSession session = sessionService.createSession(StpUtil.getLoginIdAsLong());
        Map<String, Object> data = new HashMap<>();
        data.put("sessionId", session.getId());
        data.put("title", session.getTitle());
        return Result.ok(data);
    }

    @ApiOperation("会话历史消息")
    @GetMapping("/session/{id}/messages")
    public Result<List<ChatMessage>> messages(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        sessionService.getOwned(userId, id);
        return Result.ok(messageService.listBySession(id));
    }

    @ApiOperation("删除会话")
    @DeleteMapping("/session/{id}")
    public Result<Void> deleteSession(@PathVariable Long id) {
        sessionService.deleteSession(StpUtil.getLoginIdAsLong(), id);
        return Result.ok();
    }
}
