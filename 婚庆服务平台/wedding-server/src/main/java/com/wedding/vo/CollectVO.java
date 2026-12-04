package com.wedding.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 收藏展示VO(含被收藏对象信息)
 */
@Data
public class CollectVO {

    private Long id;
    /** 1套餐/2案例 */
    private Integer collectType;
    private Long targetId;
    /** 对象名称(套餐名/案例主题) */
    private String targetName;
    /** 对象封面 */
    private String targetCover;
    /** 套餐价格(案例为空) */
    private BigDecimal targetPrice;
    /** 对象状态(套餐1上架/案例1发布,下架/未发布为0) */
    private Integer targetStatus;
    private LocalDateTime createTime;
}
