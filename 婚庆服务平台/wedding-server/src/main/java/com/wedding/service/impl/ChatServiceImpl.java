package com.wedding.service.impl;

import com.wedding.agent.dto.ChatRequest.HistoryItem;
import com.wedding.common.BusinessException;
import com.wedding.dto.BookDTO;
import com.wedding.entity.ChatSession;
import com.wedding.service.AiService;
import com.wedding.service.ChatMessageService;
import com.wedding.service.ChatService;
import com.wedding.service.ChatSessionService;
import com.wedding.service.WeddingBookService;
import com.wedding.vo.BookVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 备婚问答会话编排服务实现
 *
 * <p>支持对话式下单:Agent 输出 action(type=book)时,此处真正创建预约订单,
 * 避免"口头答应但无记录"的问题;失败时用真实原因覆盖回答。</p>
 */
@Slf4j
@Service
public class ChatServiceImpl implements ChatService {

    /** 传给 Agent 的历史条数上限(Agent 端做上下文压缩:超预算时早期对话转摘要,不丢失关键信息) */
    private static final int HISTORY_LIMIT = 20;

    @Autowired
    private ChatSessionService sessionService;

    @Autowired
    private ChatMessageService messageService;

    @Autowired
    private AiService aiService;

    @Autowired
    private WeddingBookService bookService;

    @Override
    @Transactional
    public Map<String, Object> chat(Long userId, String question, Long sessionId) {
        // 1. 确保会话
        ChatSession session = (sessionId == null)
                ? sessionService.createSession(userId)
                : sessionService.getOwned(userId, sessionId);

        // 2. 取当前提问之前的历史(多轮上下文)与最近推送的套餐卡片顺序(序号指代)
        List<HistoryItem> history = messageService.historyForAgent(session.getId(), HISTORY_LIMIT);
        List<Long> recentPackageIds = messageService.recentPackageIds(session.getId());

        // 3. 持久化用户消息;首条自动生成标题
        messageService.append(session.getId(), ChatMessageService.ROLE_USER, question);
        sessionService.updateTitleIfDefault(session, question);

        // 4. 调用 AI(携带上下文与套餐指代顺序)
        Map<String, Object> ai = aiService.chat(question, history, recentPackageIds);

        // 5. 处理对话式动作(如预约下单,真正建单而不是口头答应)
        String answer = ai.get("answer") == null ? "" : ai.get("answer").toString();
        Object action = ai.get("action");
        if (action instanceof Map && "book".equals(((Map<?, ?>) action).get("type"))) {
            answer = executeBook(userId, question, castMap(action), ai, answer);
        }

        // 6. 持久化 AI 回答(附套餐卡片JSON,便于历史会话恢复卡片)
        Object packages = ai.get("packages");
        String packagesJson = null;
        if (packages instanceof List && !((List<?>) packages).isEmpty()) {
            packagesJson = cn.hutool.json.JSONUtil.toJsonStr(packages);
        }
        messageService.append(session.getId(), ChatMessageService.ROLE_AI, answer, packagesJson);

        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", session.getId());
        result.put("answer", answer);
        result.put("fallback", ai.get("fallback"));
        result.put("packages", ai.get("packages") == null ? java.util.Collections.emptyList() : ai.get("packages"));
        return result;
    }

    /**
     * 真正执行对话式预约下单。
     * package_id 缺失时:若本次仅推送 1 张套餐卡片,自动补为该卡片;仍无法确定则不建单,
     * 保持大模型的询问回答,避免"口头答应但无记录"。
     */
    private String executeBook(Long userId, String question, Map<String, Object> action,
                               Map<String, Object> ai, String answer) {
        Object pkgObj = action.get("package_id");
        String dateStr = str(action.get("wedding_date"));
        Object guestsObj = action.get("guest_count");

        // 兜底1:大模型未给出套餐id,但本次只推了单卡 → 取该卡
        if (pkgObj == null) {
            Object pkgs = ai.get("packages");
            if (pkgs instanceof List && ((List<?>) pkgs).size() == 1) {
                Object first = ((List<?>) pkgs).get(0);
                if (first instanceof Map) {
                    pkgObj = ((Map<?, ?>) first).get("packageId");
                }
            }
        }
        if (pkgObj == null || dateStr == null || dateStr.isBlank() || guestsObj == null) {
            log.info("对话预约信息不完整,暂不建单: pkg={} date={} guests={}", pkgObj, dateStr, guestsObj);
            return answer;
        }
        try {
            long packageId = ((Number) pkgObj).longValue();
            LocalDate weddingDate = LocalDate.parse(dateStr.trim());
            int guestCount = (int) ((Number) guestsObj).doubleValue();

            BookDTO dto = new BookDTO();
            dto.setPackageId(packageId);
            dto.setWeddingDate(weddingDate);
            dto.setGuestCount(guestCount);
            dto.setRemark(str(action.get("remark")));
            bookService.submit(userId, dto);

            String bookNo = latestBookNo(userId);
            log.info("对话式预约成功: userId={} packageId={} bookNo={}", userId, packageId, bookNo);
            return answer + "\n\n✅ 预约已成功提交(预约单号:" + bookNo + "),可在「我的预约」中查看,我们会有专员尽快与您联系~";
        } catch (Exception e) {
            String msg = (e instanceof BusinessException) ? e.getMessage() : "系统繁忙,请稍后重试";
            log.warn("对话式预约失败: {}", msg);
            return "抱歉,预约未能成功:" + msg;
        }
    }

    private String latestBookNo(Long userId) {
        try {
            com.wedding.common.PageResult<BookVO> page = bookService.myBooks(userId, 1, 1);
            if (page.getRecords() != null && !page.getRecords().isEmpty()) {
                return page.getRecords().get(0).getBookNo();
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> castMap(Object o) {
        return (Map<String, Object>) o;
    }

    private String str(Object o) {
        return o == null ? "" : o.toString().trim();
    }
}
