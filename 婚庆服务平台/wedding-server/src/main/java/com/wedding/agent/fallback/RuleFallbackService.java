package com.wedding.agent.fallback;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wedding.common.Constants;
import com.wedding.entity.WeddingBook;
import com.wedding.entity.WeddingPackage;
import com.wedding.entity.WeddingReview;
import com.wedding.mapper.WeddingBookMapper;
import com.wedding.mapper.WeddingReviewMapper;
import com.wedding.vo.RecommendVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Java 规则降级推荐算法(AI Agent 不可用时的兜底)
 *
 * <p>打分规则(满分1):
 * <ul>
 *   <li>预算匹配度(0.35):1 - |price-budget|/budget</li>
 *   <li>人数匹配度(0.25):人数落在[min,max]内为1,否则按超出程度递减</li>
 *   <li>风格匹配度(0.20):风格标签包含目标风格为1,不指定风格为1</li>
 *   <li>口碑加分(0.20):预约量40% + 浏览量30% + 平均星级30%(同池内归一)</li>
 * </ul>
 */
@Service
public class RuleFallbackService {

    private static final double BUDGET_WEIGHT = 0.35;
    private static final double GUEST_WEIGHT = 0.25;
    private static final double STYLE_WEIGHT = 0.20;
    private static final double POPULARITY_WEIGHT = 0.20;
    private static final int TOP_N = 3;

    @Autowired
    private WeddingBookMapper bookMapper;

    @Autowired
    private WeddingReviewMapper reviewMapper;

    /**
     * 规则推荐
     */
    public RecommendVO recommendByRule(List<WeddingPackage> candidates,
                                       BigDecimal budget,
                                       String style,
                                       Integer guestCount) {
        RecommendVO vo = new RecommendVO();
        vo.setFallback(Boolean.TRUE);
        List<RecommendVO.RecommendItem> items = new ArrayList<>();

        if (candidates == null || candidates.isEmpty()) {
            vo.setItems(items);
            return vo;
        }

        // 口碑聚合(预约量/平均星级)
        Map<Long, Long> bookingMap = bookingCounts(candidates);
        Map<Long, Double> ratingMap = ratingAvgs(candidates);

        // 计算每个套餐的综合分
        List<Scored> scoredList = new ArrayList<>();
        for (WeddingPackage p : candidates) {
            double score = score(p, budget, style, guestCount, candidates, bookingMap, ratingMap);
            scoredList.add(new Scored(p, score, bookingMap.getOrDefault(p.getId(), 0L), ratingMap.getOrDefault(p.getId(), 0.0)));
        }

        scoredList.sort(Comparator.comparingDouble(Scored::getScore).reversed());

        for (Scored s : scoredList.subList(0, Math.min(TOP_N, scoredList.size()))) {
            WeddingPackage p = s.getPkg();
            RecommendVO.RecommendItem item = new RecommendVO.RecommendItem();
            item.setPackageId(p.getId());
            item.setName(p.getName());
            item.setCover(p.getCover());
            item.setPrice(p.getPrice());
            item.setStyleTag(p.getStyleTag());
            item.setMatchScore((int) Math.round(s.getScore() * 100));
            item.setReason(buildReason(p, budget, style, guestCount, s.bookCount, s.rating));
            items.add(item);
        }
        vo.setItems(items);
        return vo;
    }

    private double score(WeddingPackage p, BigDecimal budget, String style, Integer guestCount,
                         List<WeddingPackage> pool,
                         Map<Long, Long> bookingMap, Map<Long, Double> ratingMap) {
        double budgetScore = budgetMatch(p.getPrice(), budget);
        double guestScore = guestMatch(guestCount, p.getMinGuests(), p.getMaxGuests());
        double styleScore = styleMatch(p.getStyleTag(), style);
        double popScore = popularityScore(p, pool, bookingMap, ratingMap);
        return budgetScore * BUDGET_WEIGHT + guestScore * GUEST_WEIGHT
                + styleScore * STYLE_WEIGHT + popScore * POPULARITY_WEIGHT;
    }

    /** 口碑分(0-1):预约量/浏览量/平均星级 池内归一 */
    private double popularityScore(WeddingPackage p, List<WeddingPackage> pool,
                                   Map<Long, Long> bookingMap, Map<Long, Double> ratingMap) {
        long maxBook = pool.stream().mapToLong(x -> bookingMap.getOrDefault(x.getId(), 0L)).max().orElse(0);
        int maxView = pool.stream().mapToInt(x -> x.getViewCount() == null ? 0 : x.getViewCount()).max().orElse(0);

        double bookN = maxBook > 0 ? bookingMap.getOrDefault(p.getId(), 0L) / (double) maxBook : 0.5;
        double viewN = maxView > 0 ? (p.getViewCount() == null ? 0 : p.getViewCount()) / (double) maxView : 0.5;
        Double avg = ratingMap.get(p.getId());
        double ratingN = avg == null ? 0.5 : avg / 5.0; // 无评价按中性0.5
        return 0.4 * bookN + 0.3 * viewN + 0.3 * ratingN;
    }

    /** 每套餐预约数(排除已取消) */
    private Map<Long, Long> bookingCounts(List<WeddingPackage> candidates) {
        Map<Long, Long> map = new HashMap<>();
        for (WeddingPackage p : candidates) {
            long cnt = bookMapper.selectCount(new LambdaQueryWrapper<WeddingBook>()
                    .eq(WeddingBook::getPackageId, p.getId())
                    .ne(WeddingBook::getStatus, Constants.BOOK_STATUS_CANCELED));
            map.put(p.getId(), cnt);
        }
        return map;
    }

    /** 每套餐平均星级与是否评价 */
    private Map<Long, Double> ratingAvgs(List<WeddingPackage> candidates) {
        Map<Long, Double> map = new HashMap<>();
        List<Long> ids = new ArrayList<>();
        for (WeddingPackage p : candidates) {
            ids.add(p.getId());
        }
        if (ids.isEmpty()) {
            return map;
        }
        List<WeddingReview> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<WeddingReview>().in(WeddingReview::getPackageId, ids));
        Map<Long, List<WeddingReview>> grouped = new HashMap<>();
        for (WeddingReview r : reviews) {
            grouped.computeIfAbsent(r.getPackageId(), k -> new ArrayList<>()).add(r);
        }
        for (Map.Entry<Long, List<WeddingReview>> e : grouped.entrySet()) {
            double avg = e.getValue().stream().mapToInt(WeddingReview::getRating).average().orElse(0);
            map.put(e.getKey(), avg);
        }
        return map;
    }

    /** 预算匹配度:越接近1越匹配 */
    private double budgetMatch(BigDecimal price, BigDecimal budget) {
        if (price == null || budget == null || budget.doubleValue() <= 0) {
            return 0.5;
        }
        double diff = Math.abs(price.doubleValue() - budget.doubleValue()) / budget.doubleValue();
        return Math.max(0, 1 - diff);
    }

    /** 人数匹配度 */
    private double guestMatch(Integer guestCount, Integer min, Integer max) {
        if (guestCount == null) {
            return 0.5;
        }
        if (min == null || max == null) {
            return 0.5;
        }
        if (guestCount >= min && guestCount <= max) {
            return 1.0;
        }
        if (guestCount < min) {
            return Math.max(0, 1 - (min - guestCount) / (double) Math.max(min, 1));
        }
        return Math.max(0, 1 - (guestCount - max) / (double) Math.max(max, 1));
    }

    /** 风格匹配度 */
    private double styleMatch(String tag, String style) {
        if (StrUtil.isBlank(style) || Constants.STYLE_ANY.equals(style)) {
            return 1.0;
        }
        return (tag != null && tag.contains(style)) ? 1.0 : 0.0;
    }

    private String buildReason(WeddingPackage p, BigDecimal budget, String style, Integer guestCount,
                               Long bookCount, Double rating) {
        List<String> parts = new ArrayList<>();
        if (budgetMatch(p.getPrice(), budget) >= 0.8) {
            parts.add("预算匹配度高");
        } else if (budgetMatch(p.getPrice(), budget) >= 0.5) {
            parts.add("预算较接近");
        }
        if (guestCount != null && p.getMinGuests() != null && p.getMaxGuests() != null
                && guestCount >= p.getMinGuests() && guestCount <= p.getMaxGuests()) {
            parts.add("人数适配");
        }
        if (StrUtil.isNotBlank(style) && p.getStyleTag() != null && p.getStyleTag().contains(style)) {
            parts.add("风格契合");
        }
        if (bookCount != null && bookCount >= 3) {
            parts.add("预约人气高");
        }
        if (rating != null && rating >= 4.5) {
            parts.add("口碑好评");
        } else if (rating != null && rating >= 4.0) {
            parts.add("口碑良好");
        }
        if (parts.isEmpty()) {
            parts.add("综合匹配");
        }
        return String.join(",", parts);
    }

    /** 内部打分载体 */
    private static class Scored {
        private final WeddingPackage pkg;
        private final double score;
        private final long bookCount;
        private final double rating;

        Scored(WeddingPackage pkg, double score, long bookCount, double rating) {
            this.pkg = pkg;
            this.score = score;
            this.bookCount = bookCount;
            this.rating = rating;
        }

        WeddingPackage getPkg() {
            return pkg;
        }

        double getScore() {
            return score;
        }
    }
}
