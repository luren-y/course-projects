package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收藏(套餐/案例)
 */
@Data
@TableName("wedding_collect")
public class WeddingCollect {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 1套餐/2案例 */
    private Integer collectType;

    /** 目标ID(套餐ID或案例ID) */
    private Long targetId;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 软删除 */
    @TableLogic
    @JsonIgnore
    private Integer isDeleted;
}
