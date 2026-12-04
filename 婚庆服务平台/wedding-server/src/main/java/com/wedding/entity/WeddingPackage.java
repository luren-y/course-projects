package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 婚庆套餐
 */
@Data
@TableName("wedding_package")
public class WeddingPackage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 套餐名称 */
    private String name;

    /** 封面图 */
    private String cover;

    /** 图集(JSON数组字符串) */
    private String images;

    /** 套餐单价 */
    private BigDecimal price;

    /** 最少人数 */
    private Integer minGuests;

    /** 最多人数 */
    private Integer maxGuests;

    /** 风格标签(中式/西式/户外/教堂/草坪) */
    private String styleTag;

    /** 服务内容 */
    private String serviceContent;

    /** 浏览量 */
    private Integer viewCount;

    /** 热度(定时任务刷新) */
    private Integer hot;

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
