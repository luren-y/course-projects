package com.wedding.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wedding.common.BusinessException;
import com.wedding.common.Constants;
import com.wedding.common.PageResult;
import com.wedding.entity.WeddingKnowledge;
import com.wedding.mapper.WeddingKnowledgeMapper;
import com.wedding.service.WeddingKnowledgeService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 备婚知识库服务实现
 */
@Service
public class WeddingKnowledgeServiceImpl extends ServiceImpl<WeddingKnowledgeMapper, WeddingKnowledge>
        implements WeddingKnowledgeService {

    @Override
    public PageResult<WeddingKnowledge> adminPage(long page, long size, String keyword) {
        LambdaQueryWrapper<WeddingKnowledge> qw = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            qw.like(WeddingKnowledge::getQuestion, keyword);
        }
        qw.orderByDesc(WeddingKnowledge::getCreateTime);
        return PageResult.of(page(new Page<>(page, size), qw));
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        WeddingKnowledge k = getById(id);
        if (k == null) {
            throw new BusinessException("知识库条目不存在");
        }
        k.setStatus(status);
        updateById(k);
    }

    @Override
    public List<WeddingKnowledge> searchTop(String question, int topN) {
        List<WeddingKnowledge> all = list(new LambdaQueryWrapper<WeddingKnowledge>()
                .eq(WeddingKnowledge::getStatus, Constants.STATUS_ENABLED));
        Map<WeddingKnowledge, Integer> hitMap = new HashMap<>();
        for (WeddingKnowledge k : all) {
            int hit = 0;
            int kwHits = 0;
            // 关键词命中(人工标注,相关性最高,权重×10)
            String[] keywords = k.getKeyword() == null ? new String[0] : k.getKeyword().split(",");
            for (String kw : keywords) {
                if (StrUtil.isNotBlank(kw) && question.contains(kw.trim())) {
                    kwHits++;
                }
            }
            hit += kwHits * 10;
            // 用户问题与知识库问题的语义重叠度(最长公共子串,≥3字有效,越长权重越高)
            String q = k.getQuestion();
            if (StrUtil.isNotBlank(q)) {
                int lcs = longestCommonSubstring(question, q);
                if (lcs >= 4) {
                    hit += 3;      // 显著重叠(如"领证需要准备什么"与条目问题)
                } else if (lcs == 3) {
                    hit += 1;
                }
            }
            if (hit > 0) {
                hitMap.put(k, hit);
            }
        }
        return hitMap.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(Math.max(topN, 0))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /** 最长公共子串长度(简单 DP,字符串短,性能可接受) */
    private int longestCommonSubstring(String a, String b) {
        if (a == null || b == null || a.isEmpty() || b.isEmpty()) {
            return 0;
        }
        int n = a.length(), m = b.length();
        int[][] dp = new int[n + 1][m + 1];
        int best = 0;
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                    best = Math.max(best, dp[i][j]);
                }
            }
        }
        return best;
    }
}
