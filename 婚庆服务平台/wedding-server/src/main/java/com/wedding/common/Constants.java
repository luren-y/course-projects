package com.wedding.common;

/**
 * 业务常量
 */
public interface Constants {

    /* ==================== 通用状态 ==================== */
    /** 启用/上架/发布 */
    int STATUS_ENABLED = 1;
    /** 禁用/下架/未发布 */
    int STATUS_DISABLED = 0;

    /* ==================== 预约订单状态 ==================== */
    /** 待处理 */
    int BOOK_STATUS_PENDING = 0;
    /** 已联系 */
    int BOOK_STATUS_CONTACTED = 1;
    /** 已完成 */
    int BOOK_STATUS_FINISHED = 2;
    /** 已取消 */
    int BOOK_STATUS_CANCELED = 3;

    /* ==================== 收藏类型 ==================== */
    /** 收藏-套餐 */
    int COLLECT_TYPE_PACKAGE = 1;
    /** 收藏-案例 */
    int COLLECT_TYPE_CASE = 2;

    /* ==================== 轮播图链接类型 ==================== */
    /** 无链接 */
    int BANNER_LINK_NONE = 0;
    /** 链接套餐 */
    int BANNER_LINK_PACKAGE = 1;
    /** 链接案例 */
    int BANNER_LINK_CASE = 2;

    /* ==================== AI 相关 ==================== */
    /** 默认风格,未指定 */
    String STYLE_ANY = "任意";
}
