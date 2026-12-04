package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 套餐评价
 */
@Data
@TableName("wedding_review")
public class WeddingReview {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 套餐ID */
    private Long packageId;

    /** 评价用户ID */
    private Long userId;

    /** 评分1-5 */
    private Integer rating;

    /** 评价内容 */
    private String content;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 软删除 */
    @TableLogic
    @JsonIgnore
    private Integer isDeleted;
}
