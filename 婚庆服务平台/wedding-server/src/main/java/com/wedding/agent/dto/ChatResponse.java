package com.wedding.agent.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

/**
 * 备婚问答响应(Agent 返回润色后的回答)
 */
@Data
public class ChatResponse {

    /** 润色后的回答文本 */
    private String answer;

    /** 可执行动作(预约下单等;Agent 按需输出) */
    @JsonProperty("action")
    private Map<String, Object> action;
}
