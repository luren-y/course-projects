package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 备婚问答消息(0用户/1AI)
 */
@Data
@TableName("chat_message")
public class ChatMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会话ID */
    private Long sessionId;

    /** 0用户/1AI */
    private Integer role;

    /** 消息内容 */
    private String content;

    /** 套餐卡片JSON数组(可选,仅AI推荐消息) */
    private String packages;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 软删除 */
    @TableLogic
    @JsonIgnore
    private Integer isDeleted;
}
