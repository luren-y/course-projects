package com.wedding.agent.dto;

import lombok.Data;

import java.util.List;

/**
 * 备婚问答请求(发给 Python Agent)
 */
@Data
public class ChatRequest {

    /** 用户问题 */
    private String question;

    /** 知识库相关片段(Top3) */
    private List<Fragment> fragments;

    /** 历史对话上下文(最近N条,role: user/assistant) */
    private List<HistoryItem> history;

    @Data
    public static class Fragment {
        private String question;
        private String answer;
    }

    @Data
    public static class HistoryItem {
        /** user 或 assistant */
        private String role;
        private String content;
    }
}
