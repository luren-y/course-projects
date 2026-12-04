package com.wedding.agent.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 套餐推荐请求(发给 Python Agent)
 */
@Data
public class RecommendRequest {

    /** 用户预算 */
    private BigDecimal budget;

    /** 婚礼风格 */
    private String style;

    /** 宾客人数 */
    private Integer guestCount;

    /** 候选套餐简略列表(SpringBoot 已预过滤) */
    private List<Candidate> candidates;

    @Data
    public static class Candidate {
        private Long id;
        private String name;
        private BigDecimal price;
        private Integer minGuests;
        private Integer maxGuests;
        private String styleTag;
        /** 浏览量 */
        private Integer viewCount;
        /** 预约量(排除取消) */
        private Long bookCount;
        /** 平均评分(无评价为 null) */
        private Double ratingAvg;
        /** 评价数 */
        private Long ratingCount;
    }
}
