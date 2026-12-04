package com.wedding.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wedding.common.Constants;
import com.wedding.entity.WeddingBook;
import com.wedding.entity.WeddingKnowledge;
import com.wedding.entity.WeddingPackage;
import com.wedding.entity.WeddingReview;
import com.wedding.mapper.WeddingBookMapper;
import com.wedding.mapper.WeddingKnowledgeMapper;
import com.wedding.mapper.WeddingReviewMapper;
import com.wedding.service.PackageRagService;
import com.wedding.service.WeddingPackageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 套餐 RAG 同步服务实现
 *
 * <p>套餐以「知识库条目(source=1, target_id=套餐id)」的形式进入检索库:
 * 上架/编辑套餐 → 生成或更新条目;下架/删除套餐 → 禁用条目。
 * 问答侧通过关键词判断套餐意图,把套餐列表作为候选喂给大模型组织推荐。
 */
@Slf4j
@Service
public class PackageRagServiceImpl extends ServiceImpl<WeddingKnowledgeMapper, WeddingKnowledge>
        implements PackageRagService {

    /**
     * 套餐意图识别(避免误弹卡片):
     * - 强触发:问题含"套餐"(如"有什么套餐/XX套餐怎么样/预约XX套餐")
     * - 店铺问询:含本店类词且同时含索要类词(有/推荐/卖/价格等)
     * - 排除:纯问营业信息(地址/电话/几点…)且不含"套餐"
     */
    private static final List<String> SHOP_WORDS = Arrays.asList(
            "本店", "贵店", "店里", "你们家", "你们店", "你们这边"
    );

    private static final List<String> ASK_WORDS = Arrays.asList(
            "有什么", "有哪些", "推荐", "在售", "卖", "价格", "多少钱", "报价"
    );

    private static final List<String> SHOP_INFO_WORDS = Arrays.asList(
            "营业", "地址", "电话", "几点", "开门", "关门", "位置", "怎么走", "在哪里", "人工", "客服", "联系"
    );

    @Autowired
    private WeddingPackageService packageService;

    @Autowired
    private WeddingBookMapper bookMapper;

    @Autowired
    private WeddingReviewMapper reviewMapper;

    @Override
    public void syncPackage(WeddingPackage pkg) {
        if (pkg == null || pkg.getId() == null) {
            return;
        }
        try {
            WeddingKnowledge exist = getOne(new LambdaQueryWrapper<WeddingKnowledge>()
                    .eq(WeddingKnowledge::getSource, SOURCE_PACKAGE)
                    .eq(WeddingKnowledge::getTargetId, pkg.getId()));
            if (exist == null) {
                exist = new WeddingKnowledge();
                exist.setSource(SOURCE_PACKAGE);
                exist.setTargetId(pkg.getId());
                exist.setStatus(pkg.getStatus() == null ? 1 : pkg.getStatus());
            }
            exist.setKeyword(buildKeyword(pkg));
            exist.setQuestion(buildQuestion(pkg));
            exist.setAnswer(buildAnswer(pkg));
            // 仅上架套餐的条目启用
            exist.setStatus(pkg.getStatus() == null ? 1 : pkg.getStatus());
            saveOrUpdate(exist);
            log.info("套餐RAG同步完成: 套餐[{}] → 知识条目id={}", pkg.getName(), exist.getId());
        } catch (Exception e) {
            log.error("套餐RAG同步失败: id={}", pkg.getId(), e);
        }
    }

    @Override
    public void disablePackage(Long packageId) {
        if (packageId == null) {
            return;
        }
        try {
            WeddingKnowledge exist = getOne(new LambdaQueryWrapper<WeddingKnowledge>()
                    .eq(WeddingKnowledge::getSource, SOURCE_PACKAGE)
                    .eq(WeddingKnowledge::getTargetId, packageId));
            if (exist != null && exist.getStatus() == 1) {
                exist.setStatus(0);
                updateById(exist);
                log.info("套餐RAG条目已禁用: targetId={}", packageId);
            }
        } catch (Exception e) {
            log.error("套餐RAG禁用失败: id={}", packageId, e);
        }
    }

    @Override
    public boolean isPackageIntent(String question) {
        if (StrUtil.isBlank(question)) {
            return false;
        }
        String text = question.trim();
        // 1) 强触发:出现"套餐"(具体套餐/推荐套餐/预约套餐等)
        if (text.contains("套餐")) {
            // 纯营业信息问询且无套餐上下文 → 不算(极少见,双保险)
            return true;
        }
        // 2) 纯店铺营业信息问询(无"套餐")→ 不弹卡片
        boolean askShopInfo = SHOP_INFO_WORDS.stream().anyMatch(text::contains);
        if (askShopInfo) {
            return false;
        }
        // 3) 店铺类问询需同时出现"索要"语义(如"本店有什么")
        boolean hasShop = SHOP_WORDS.stream().anyMatch(text::contains);
        boolean hasAsk = ASK_WORDS.stream().anyMatch(text::contains);
        return hasShop && hasAsk;
    }

    @Override
    public List<WeddingPackage> topPackages(int limit) {
        return packageService.hotTop(Math.max(limit, 1));
    }

    @Override
    public List<WeddingPackage> matchByQuestion(String question, List<WeddingPackage> candidates) {
        if (candidates == null || candidates.isEmpty() || StrUtil.isBlank(question)) {
            return null;
        }
        String q = question.trim();
        List<ScoredPkg> scored = new java.util.ArrayList<>();
        for (WeddingPackage p : candidates) {
            int score = matchScore(p, q);
            if (score > 0) {
                scored.add(new ScoredPkg(p, score, p.getHot() == null ? 0 : p.getHot()));
            }
        }
        if (scored.isEmpty()) {
            return null; // 未指名,由调用方回退全量
        }
        scored.sort((a, b) -> {
            if (a.score != b.score) {
                return Integer.compare(b.score, a.score);
            }
            return Integer.compare(b.hot, a.hot);
        });
        return scored.stream().map(s -> s.pkg).collect(Collectors.toList());
    }

    /** 套餐匹配得分:全名/去符号名=3,名首段=2,风格词=1 */
    private int matchScore(WeddingPackage pkg, String question) {
        String name = StrUtil.blankToDefault(pkg.getName(), "");
        String nameClean = name.replaceAll("[·•.:：\\s\\-]", "");
        String style = StrUtil.blankToDefault(pkg.getStyleTag(), "");
        // 全名(原样或去符号)命中
        if (name.length() >= 2 && question.contains(name)) {
            return 3;
        }
        if (nameClean.length() >= 2 && question.contains(nameClean)) {
            return 3;
        }
        // 套餐名首段命中(如"浪漫唯美")
        String first = name.split("[·•.:：]")[0].trim();
        if (first.length() >= 2 && question.contains(first)) {
            return 2;
        }
        // 风格词命中(如问"中式套餐")
        if (style.length() >= 2 && question.contains(style)) {
            return 1;
        }
        return 0;
    }

    /** 匹配载体 */
    private static class ScoredPkg {
        private final WeddingPackage pkg;
        private final int score;
        private final int hot;

        ScoredPkg(WeddingPackage pkg, int score, int hot) {
            this.pkg = pkg;
            this.score = score;
            this.hot = hot;
        }
    }

    @Override
    public String renderPackages(List<WeddingPackage> packages) {
        if (packages == null || packages.isEmpty()) {
            return "本店当前暂无可推荐的套餐,欢迎稍后再来咨询~";
        }
        StringBuilder sb = new StringBuilder("本店为您推荐以下婚庆套餐:\n");
        int i = 1;
        // 预约量与评分聚合(供文案展示真实口碑)
        Map<Long, Long> books = bookingCounts(packages);
        Map<Long, double[]> rate = ratingInfo(packages); // id -> [avg, count]
        for (WeddingPackage p : packages) {
            double[] rc = rate.get(p.getId());
            String rateText = (rc == null || rc[1] == 0)
                    ? "暂无评价" : String.format("评分%.1f(%d人评)", rc[0], (int) rc[1]);
            sb.append(i++).append(". (套餐id=").append(p.getId()).append(") ").append(p.getName())
                    .append(" | 价格 ").append(p.getPrice()).append(" 元")
                    .append(" | 风格 ").append(StrUtil.blankToDefault(p.getStyleTag(), "通用"))
                    .append(" | 适用 ").append(StrUtil.nullToEmpty(String.valueOf(p.getMinGuests())))
                    .append("-").append(StrUtil.nullToEmpty(String.valueOf(p.getMaxGuests()))).append(" 人")
                    .append(" | 热度:预约").append(books.getOrDefault(p.getId(), 0L)).append("单/浏览")
                    .append(p.getViewCount() == null ? 0 : p.getViewCount()).append("次")
                    .append(" | 口碑:").append(rateText);
            if (StrUtil.isNotBlank(p.getServiceContent())) {
                String brief = p.getServiceContent();
                sb.append("\n   简介: ").append(brief.length() > 60 ? brief.substring(0, 60) + "..." : brief);
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private Map<Long, Long> bookingCounts(List<WeddingPackage> packages) {
        Map<Long, Long> map = new HashMap<>();
        for (WeddingPackage p : packages) {
            map.put(p.getId(), bookMapper.selectCount(new LambdaQueryWrapper<WeddingBook>()
                    .eq(WeddingBook::getPackageId, p.getId())
                    .ne(WeddingBook::getStatus, Constants.BOOK_STATUS_CANCELED)));
        }
        return map;
    }

    /** id -> [平均评分, 评价数] */
    private Map<Long, double[]> ratingInfo(List<WeddingPackage> packages) {
        List<Long> ids = packages.stream().map(WeddingPackage::getId).collect(Collectors.toList());
        Map<Long, double[]> map = new HashMap<>();
        if (ids.isEmpty()) {
            return map;
        }
        List<WeddingReview> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<WeddingReview>().in(WeddingReview::getPackageId, ids));
        Map<Long, List<WeddingReview>> grouped = new HashMap<>();
        for (WeddingReview r : reviews) {
            grouped.computeIfAbsent(r.getPackageId(), k -> new java.util.ArrayList<>()).add(r);
        }
        grouped.forEach((pid, list) -> {
            double avg = list.stream().mapToInt(WeddingReview::getRating).average().orElse(0);
            map.put(pid, new double[]{avg, list.size()});
        });
        return map;
    }

    /** 关键词:套餐名 + 风格 + "套餐" */
    private String buildKeyword(WeddingPackage pkg) {
        List<String> parts = new java.util.ArrayList<>();
        parts.add("套餐");
        if (StrUtil.isNotBlank(pkg.getName())) {
            parts.add(pkg.getName());
            // 名称去符号后加一次,增强命中
            parts.add(pkg.getName().replaceAll("[·•.:：]", ""));
        }
        if (StrUtil.isNotBlank(pkg.getStyleTag())) {
            parts.add(pkg.getStyleTag());
        }
        return String.join(",", parts);
    }

    private String buildQuestion(WeddingPackage pkg) {
        return StrUtil.blankToDefault(pkg.getName(), "本店套餐") + "套餐介绍";
    }

    private String buildAnswer(WeddingPackage pkg) {
        StringBuilder sb = new StringBuilder();
        sb.append("【套餐名称】").append(StrUtil.blankToDefault(pkg.getName(), "-")).append("\n");
        sb.append("【套餐价格】").append(pkg.getPrice()).append(" 元\n");
        sb.append("【婚礼风格】").append(StrUtil.blankToDefault(pkg.getStyleTag(), "通用")).append("\n");
        sb.append("【适用人数】").append(pkg.getMinGuests()).append("-").append(pkg.getMaxGuests()).append(" 人\n");
        sb.append("【热度】").append(pkg.getHot() == null ? 0 : pkg.getHot()).append("\n");
        sb.append("【服务内容】").append(StrUtil.blankToDefault(pkg.getServiceContent(), "-")).append("\n");
        sb.append("【套餐图集】").append(StrUtil.blankToDefault(pkg.getImages(), "-"));
        return sb.toString();
    }
}
