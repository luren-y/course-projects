package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 婚礼案例
 */
@Data
@TableName("wedding_case")
public class WeddingCase {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 案例主题 */
    private String title;

    /** 封面图 */
    private String cover;

    /** 图集(JSON数组字符串) */
    private String images;

    /** 案例描述 */
    private String description;

    /** 1已发布/0未发布 */
    private Integer status;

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
