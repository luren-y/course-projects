package com.wedding.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * AI 备婚问答请求(支持会话上下文)
 */
@Data
public class AiChatDTO {

    @NotBlank(message = "请输入您的问题")
    @Size(max = 500, message = "问题最长500字符")
    private String question;

    /** 会话ID(为空则自动创建新会话) */
    private Long sessionId;
}
