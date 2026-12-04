package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约订单
 */
@Data
@TableName("wedding_book")
public class WeddingBook {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 */
    private String bookNo;

    /** 用户ID */
    private Long userId;

    /** 套餐ID */
    private Long packageId;

    /** 婚礼日期 */
    private LocalDate weddingDate;

    /** 宾客人数 */
    private Integer guestCount;

    /** 备注 */
    private String remark;

    /** 0待处理/1已联系/2已完成/3已取消 */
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
