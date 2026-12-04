-- 套餐评价表(仅已完成订单用户可评价)
USE wedding_db;

DROP TABLE IF EXISTS wedding_review;

CREATE TABLE wedding_review (
    id          BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    package_id  BIGINT         NOT NULL COMMENT '套餐ID',
    user_id     BIGINT         NOT NULL COMMENT '评价用户ID',
    rating      TINYINT        NOT NULL DEFAULT 5 COMMENT '评分1-5',
    content     VARCHAR(1000)  DEFAULT NULL COMMENT '评价内容',
    create_time DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    is_deleted  TINYINT        NOT NULL DEFAULT 0 COMMENT '软删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_package (user_id, package_id),
    KEY idx_review_package (package_id, is_deleted)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '套餐评价表';
