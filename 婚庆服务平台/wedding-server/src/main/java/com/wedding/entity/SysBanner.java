package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 首页轮播图
 */
@Data
@TableName("sys_banner")
public class SysBanner {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 图片URL */
    private String imageUrl;

    /** 0无链接/1套餐/2案例 */
    private Integer linkType;

    /** 链接目标ID */
    private Long targetId;

    /** 排序(升序) */
    private Integer sort;

    /** 1上架/0下架 */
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
