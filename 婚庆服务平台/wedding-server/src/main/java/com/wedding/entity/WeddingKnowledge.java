package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 备婚知识库
 */
@Data
@TableName("wedding_knowledge")
public class WeddingKnowledge {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关键词(逗号分隔) */
    private String keyword;

    /** 问题 */
    private String question;

    /** 答案 */
    private String answer;

    /** 1启用/0禁用 */
    private Integer status;

    /** 0手工维护/1套餐自动同步 */
    private Integer source;

    /** 关联目标ID(套餐同步条目对应套餐id) */
    private Long targetId;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 软删除 */
    @TableLogic
    @JsonIgnore
    private Integer isDeleted;
}
