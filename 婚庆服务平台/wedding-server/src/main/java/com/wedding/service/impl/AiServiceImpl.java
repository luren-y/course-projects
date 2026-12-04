package com.wedding.service.impl;

import com.wedding.agent.AgentClient;
import com.wedding.agent.AgentException;
import com.wedding.agent.dto.ChatRequest;
import com.wedding.agent.dto.ChatResponse;
import com.wedding.agent.dto.RecommendRequest;
import com.wedding.agent.dto.RecommendResponse;
import com.wedding.agent.fallback.ChatFallbackService;
import com.wedding.agent.fallback.RuleFallbackService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wedding.common.Constants;
import com.wedding.dto.AiRecommendDTO;
import com.wedding.entity.WeddingBook;
import com.wedding.entity.WeddingKnowledge;
import com.wedding.entity.WeddingPackage;
import com.wedding.entity.WeddingReview;
import com.wedding.mapper.WeddingBookMapper;
import com.wedding.mapper.WeddingReviewMapper;
import com.wedding.service.AiService;
import com.wedding.service.PackageRagService;
import com.wedding.service.WeddingKnowledgeService;
import com.wedding.service.WeddingPackageService;
import com.wedding.vo.RecommendVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * AI 智能服务实现
 *
 * <p>降级机制:
 * <ul>
 *   <li>推荐:Agent超时/5xx/非JSON/幻觉ID全过滤 → 规则算法</li>
 *   <li>问答:无知识片段不调Agent;Agent异常 → 返回知识库原文</li>
 * </ul>
 */
@Slf4j
@Service
public class AiServiceImpl implements AiService {

    @Autowired
    private AgentClient agentClient;

    @Autowired
    private RuleFallbackService ruleFallback;

    @Autowired
    private ChatFallbackService chatFallback;

    @Autowired
    private WeddingPackageService packageService;

    @Autowired
    private WeddingKnowledgeService knowledgeService;

    @Autowired
    private PackageRagService packageRagService;

    @Autowired
    private WeddingBookMapper bookMapper;

    @Autowired
    private WeddingReviewMapper reviewMapper;

    /** 每套餐预约数(排除已取消) */
    private Map<Long, Long> bookingCounts(List<WeddingPackage> packages) {
        Map<Long, Long> map = new HashMap<>();
        for (WeddingPackage p : packages) {
            map.put(p.getId(), bookMapper.selectCount(new LambdaQueryWrapper<WeddingBook>()
                    .eq(WeddingBook::getPackageId, p.getId())
                    .ne(WeddingBook::getStatus, Constants.BOOK_STATUS_CANCELED)));
        }
        return map;
    }

    /** 每套餐平均评分 */
    private Map<Long, Double> ratingAvgs(List<WeddingPackage> packages) {
        Map<Long, List<WeddingReview>> grouped = groupedReviews(packages);
        Map<Long, Double> map = new HashMap<>();
        grouped.forEach((k, list) ->
                map.put(k, list.stream().mapToInt(WeddingReview::getRating).average().orElse(0)));
        return map;
    }

    /** 每套餐评价数 */
    private Map<Long, Long> ratingCounts(List<WeddingPackage> packages) {
        Map<Long, List<WeddingReview>> grouped = groupedReviews(packages);
        Map<Long, Long> map = new HashMap<>();
        grouped.forEach((k, list) -> map.put(k, (long) list.size()));
        return map;
    }

    private Map<Long, List<WeddingReview>> groupedReviews(List<WeddingPackage> packages) {
        List<Long> ids = packages.stream().map(WeddingPackage::getId).collect(Collectors.toList());
        if (ids.isEmpty()) {
            return new HashMap<>();
        }
        List<WeddingReview> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<WeddingReview>().in(WeddingReview::getPackageId, ids));
        Map<Long, List<WeddingReview>> grouped = new HashMap<>();
        for (WeddingReview r : reviews) {
            grouped.computeIfAbsent(r.getPackageId(), k -> new ArrayList<>()).add(r);
        }
        return grouped;
    }

    @Override
    public RecommendVO recommend(AiRecommendDTO dto) {
        // 1. 后端预过滤候选套餐
        List<WeddingPackage> candidates = packageService.filterCandidates(dto.getBudget(), dto.getGuestCount());
        if (candidates.isEmpty()) {
            RecommendVO vo = new RecommendVO();
            vo.setItems(Collections.emptyList());
            vo.setFallback(Boolean.FALSE);
            return vo;
        }

        // 2. 尝试调用 Agent
        try {
            // 2.1 口碑数据(预约量/平均评分)供大模型参考
            Map<Long, Long> bookingMap = bookingCounts(candidates);
            Map<Long, Double> ratingMap = ratingAvgs(candidates);
            Map<Long, Long> ratingCountMap = ratingCounts(candidates);

            RecommendRequest req = new RecommendRequest();
            req.setBudget(dto.getBudget());
            req.setStyle(dto.getStyle());
            req.setGuestCount(dto.getGuestCount());
            List<RecommendRequest.Candidate> cands = candidates.stream().map(p -> {
                RecommendRequest.Candidate c = new RecommendRequest.Candidate();
                c.setId(p.getId());
                c.setName(p.getName());
                c.setPrice(p.getPrice());
                c.setMinGuests(p.getMinGuests());
                c.setMaxGuests(p.getMaxGuests());
                c.setStyleTag(p.getStyleTag());
                c.setViewCount(p.getViewCount());
                c.setBookCount(bookingMap.getOrDefault(p.getId(), 0L));
                c.setRatingAvg(ratingMap.get(p.getId()));
                c.setRatingCount(ratingCountMap.getOrDefault(p.getId(), 0L));
                return c;
            }).collect(Collectors.toList());
            req.setCandidates(cands);

            Set<Long> validIds = candidates.stream().map(WeddingPackage::getId).collect(Collectors.toSet());
            RecommendResponse resp = agentClient.recommend(req, validIds);

            // 3. 校验:有效推荐为空 → 降级
            if (resp.getRecommendIds() == null || resp.getRecommendIds().isEmpty()) {
                log.warn("Agent返回有效推荐为空,降级规则算法");
                return ruleFallback.recommendByRule(candidates, dto.getBudget(), dto.getStyle(), dto.getGuestCount());
            }

            // 4. 组装完整套餐信息
            List<RecommendVO.RecommendItem> items = new ArrayList<>();
            List<Integer> scores = resp.getMatchScore();
            for (int i = 0; i < resp.getRecommendIds().size(); i++) {
                Long pid = resp.getRecommendIds().get(i);
                WeddingPackage p = packageService.getById(pid);
                if (p == null) {
                    continue;
                }
                RecommendVO.RecommendItem item = new RecommendVO.RecommendItem();
                item.setPackageId(p.getId());
                item.setName(p.getName());
                item.setCover(p.getCover());
                item.setPrice(p.getPrice());
                item.setStyleTag(p.getStyleTag());
                item.setReason(resp.getReason());
                item.setMatchScore(scores != null && scores.size() > i ? scores.get(i) : 80);
                items.add(item);
            }
            if (items.isEmpty()) {
                return ruleFallback.recommendByRule(candidates, dto.getBudget(), dto.getStyle(), dto.getGuestCount());
            }
            RecommendVO vo = new RecommendVO();
            vo.setItems(items);
            vo.setFallback(Boolean.FALSE);
            return vo;
        } catch (AgentException e) {
            log.warn("Agent不可用,降级规则算法: {}", e.getMessage());
            return ruleFallback.recommendByRule(candidates, dto.getBudget(), dto.getStyle(), dto.getGuestCount());
        }
    }

    @Override
    public Map<String, Object> chat(String question, List<ChatRequest.HistoryItem> history,
                                    List<Long> recentPackageIds) {
        Map<String, Object> result = new HashMap<>();
        // 1. 知识库关键词检索Top3
        List<WeddingKnowledge> fragments = knowledgeService.searchTop(question, 3);

        // 2. 套餐意图:识别用户所指的套餐(名称/风格指名,或"套餐一/第一个"序号指代)
        boolean pkgIntent = packageRagService.isPackageIntent(question);
        List<WeddingPackage> packages = pickPackages(question, pkgIntent, recentPackageIds);
        result.put("packages", buildPackageCards(packages));

        // 3. 调用 Agent(所选套餐并入片段,由大模型组织推荐或回答)
        try {
            ChatRequest req = new ChatRequest();
            req.setQuestion(question);
            List<ChatRequest.Fragment> fs = fragments.stream().map(k -> {
                ChatRequest.Fragment f = new ChatRequest.Fragment();
                f.setQuestion(k.getQuestion());
                f.setAnswer(k.getAnswer());
                return f;
            }).collect(Collectors.toList());
            if (!packages.isEmpty()) {
                ChatRequest.Fragment pf = new ChatRequest.Fragment();
                pf.setQuestion("本店在售婚庆套餐");
                pf.setAnswer(packageRagService.renderPackages(packages));
                fs.add(pf);
            }
            req.setFragments(fs);
            req.setHistory(history);

            ChatResponse resp = agentClient.knowledgeChat(req);
            result.put("answer", resp.getAnswer());
            result.put("fallback", Boolean.FALSE);
            if (resp.getAction() != null) {
                result.put("action", resp.getAction());
            }
        } catch (AgentException e) {
            log.warn("Agent不可用,降级为本地智能客服兜底: {}", e.getMessage());
            result.put("answer", buildFallbackAnswer(question, fragments, packages));
            result.put("fallback", Boolean.TRUE);
        }
        return result;
    }

    /**
     * 决定问答中推送哪些套餐卡片:
     * <ol>
     *   <li>序号指代优先(基于会话最近推送的列表,如"套餐一/第一个" → 列表第1个)</li>
     *   <li>其次名称/风格指名(如"浪漫唯美套餐"、"中式套餐")</li>
     *   <li>无上文时按当前热门列表解析序号</li>
     *   <li>均未命中 → 全部在售套餐(泛问)</li>
     * </ol>
     */
    private List<WeddingPackage> pickPackages(String question, boolean pkgIntent, List<Long> recentPackageIds) {
        if (!pkgIntent) {
            return Collections.emptyList();
        }
        List<WeddingPackage> all = packageRagService.topPackages(8);
        if (all.isEmpty()) {
            return Collections.emptyList();
        }
        // 1) 序号指代(基于用户上次看到的列表顺序)
        int idx = parsePackageIndex(question);
        if (idx != 0) {
            List<WeddingPackage> ref = recentPackageIds != null && !recentPackageIds.isEmpty()
                    ? pickByIds(all, recentPackageIds)
                    : all;
            int pos = idx == -1 ? ref.size() : idx; // -1 表示最后一个
            if (pos >= 1 && pos <= ref.size()) {
                WeddingPackage target = ref.get(pos - 1);
                return Collections.singletonList(target);
            }
        }
        // 2) 名称/风格指名
        List<WeddingPackage> matched = packageRagService.matchByQuestion(question, all);
        if (matched != null && !matched.isEmpty()) {
            return matched;
        }
        // 3) 泛问 → 全部
        return all;
    }

    /** 按 id 顺序从全部套餐中取出(保持传入顺序) */
    private List<WeddingPackage> pickByIds(List<WeddingPackage> all, List<Long> ids) {
        Map<Long, WeddingPackage> byId = all.stream()
                .collect(Collectors.toMap(WeddingPackage::getId, p -> p, (a, b) -> a));
        List<WeddingPackage> out = new ArrayList<>();
        for (Long id : ids) {
            WeddingPackage p = byId.get(id);
            if (p != null) {
                out.add(p);
            }
        }
        return out;
    }

    /** 解析序号指代:返回1-based位置;0=未指代;-1=最后一个 */
    private int parsePackageIndex(String question) {
        if (question == null || question.isBlank()) {
            return 0;
        }
        String t = question.trim();
        if (t.contains("最后") || t.contains("末位") || t.contains("最后一张")) {
            return -1;
        }
        // 中文数字与阿拉伯数字映射
        String[] cn = {"零", "一", "二", "两", "三", "四", "五", "六", "七", "八", "九", "十"};
        String[] patterns = {
                "第([0-9]+)个", "第([0-9]+)号", "第([0-9]+)",
                "([0-9]+)号套餐", "套餐([0-9]+)",
                "第一个", "第二个", "第三个", "第四个", "第五个", "第六个", "第七个", "第八个", "第九个", "第十个",
                "套餐一", "套餐二", "套餐三", "套餐四", "套餐五", "套餐六", "套餐七", "套餐八", "套餐九", "套餐十",
                "一号套餐", "二号套餐", "三号套餐", "四号套餐", "五号套餐"
        };
        // 阿拉伯数字模式
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("第([0-9]+)(个|号)?|[0-9]+号套餐|套餐([0-9]+)");
        java.util.regex.Matcher m = p.matcher(t);
        if (m.find()) {
            for (int g = 1; g <= m.groupCount(); g++) {
                String v = m.group(g);
                if (v != null && !v.isBlank() && v.matches("\\d+")) {
                    return Integer.parseInt(v);
                }
            }
        }
        // 中文数字/固定词
        for (int i = 0; i < cn.length; i++) {
            if (t.contains("第" + cn[i] + "个") || t.contains(cn[i] + "号套餐")
                    || (i >= 1 && t.contains("套餐" + cn[i]))) {
                return i == 0 ? 0 : i;
            }
        }
        return 0;
    }

    /** 套餐卡片数据(供前端卡片展示) */
    private List<Map<String, Object>> buildPackageCards(List<WeddingPackage> packages) {
        if (packages == null || packages.isEmpty()) {
            return Collections.emptyList();
        }
        return packages.stream().map(p -> {
            Map<String, Object> card = new HashMap<>();
            card.put("packageId", p.getId());
            card.put("name", p.getName());
            card.put("cover", p.getCover());
            card.put("price", p.getPrice());
            card.put("styleTag", p.getStyleTag());
            card.put("minGuests", p.getMinGuests());
            card.put("maxGuests", p.getMaxGuests());
            card.put("hot", p.getHot());
            return card;
        }).collect(Collectors.toList());
    }

    /**
     * Agent 不可用时的智能客服式兜底:
     * <ul>
     *   <li>问候语 → 自然开场</li>
     *   <li>询问本店套餐 → 简短引导(套餐由前端卡片展示)</li>
     *   <li>非婚庆领域问题 → 随机拒答话术</li>
     *   <li>领域内且知识库命中 → 返回最相关片段原文</li>
     *   <li>领域内但知识库无资料 → 随机引导话术</li>
     * </ul>
     */
    private String buildFallbackAnswer(String question, List<WeddingKnowledge> fragments,
                                       List<WeddingPackage> packages) {
        if (chatFallback.isGreeting(question)) {
            return chatFallback.randomGreeting();
        }
        if (chatFallback.isThanks(question)) {
            return chatFallback.randomThanks();
        }
        if (chatFallback.isGoodbye(question)) {
            return chatFallback.randomGoodbye();
        }
        // 询问本店套餐 → 简短引导语,卡片由前端渲染(避免与卡片重复罗列)
        if (packages != null && !packages.isEmpty()) {
            return "为您找到了" + packages.size() + "款在售套餐,点击下方卡片即可查看详情与预约哦~";
        }
        // Java 端已检索到相关片段 → 优先直接回答(不因领域词误判拒答)
        if (fragments != null && !fragments.isEmpty()) {
            return fragments.get(0).getAnswer();
        }
        if (!chatFallback.isWeddingDomain(question)) {
            return chatFallback.randomRefusal();
        }
        return chatFallback.randomInDomainNoData();
    }
}
