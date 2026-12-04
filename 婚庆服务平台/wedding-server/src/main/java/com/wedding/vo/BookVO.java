package com.wedding.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约订单展示VO(含套餐与用户冗余信息)
 */
@Data
public class BookVO {

    private Long id;
    private String bookNo;
    private Long userId;
    private String username;
    private Long packageId;
    private String packageName;
    private String packageCover;
    /** 套餐是否已下架(1已下架/0正常) */
    private Integer packageOffShelf;
    private LocalDate weddingDate;
    private Integer guestCount;
    private String remark;
    private Integer status;
    private LocalDateTime createTime;
}
