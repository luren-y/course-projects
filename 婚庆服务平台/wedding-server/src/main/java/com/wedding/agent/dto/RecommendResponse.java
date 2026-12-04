package com.wedding.agent.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 套餐推荐响应(Agent 返回,已校验过滤幻觉ID)
 */
@Data
public class RecommendResponse {

    /** 推荐套餐ID(Top3) */
    @JsonProperty("recommend_ids")
    private List<Long> recommendIds;

    /** 推荐理由 */
    private String reason;

    /** 匹配分数(0-100,与recommendIds一一对应) */
    @JsonProperty("match_score")
    private List<Integer> matchScore;
}
