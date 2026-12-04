package com.wedding.vo;

import lombok.Data;

import java.util.List;

/**
 * AI 套餐推荐结果
 */
@Data
public class RecommendVO {

    /** 推荐套餐列表 */
    private List<RecommendItem> items;

    /** 是否使用降级规则(AI不可用时的规则算法):true=降级 */
    private Boolean fallback;

    @Data
    public static class RecommendItem {
        private Long packageId;
        private String name;
        private String cover;
        private java.math.BigDecimal price;
        private String styleTag;
        /** 推荐理由 */
        private String reason;
        /** 匹配分数 0-100 */
        private Integer matchScore;
    }
}
