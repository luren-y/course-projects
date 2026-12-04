-- 会话与消息表(备婚问答记忆功能)
USE wedding_db;

DROP TABLE IF EXISTS chat_message;
DROP TABLE IF EXISTS chat_session;

-- 会话表
CREATE TABLE chat_session (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NOT NULL COMMENT '用户ID',
    title       VARCHAR(100) NOT NULL DEFAULT '新会话' COMMENT '会话标题(首问前20字)',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间(最近对话)',
    is_deleted  TINYINT      NOT NULL DEFAULT 0 COMMENT '软删除',
    PRIMARY KEY (id),
    KEY idx_session_user (user_id, is_deleted)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '备婚问答会话表';

-- 消息表
CREATE TABLE chat_message (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    session_id  BIGINT       NOT NULL COMMENT '会话ID',
    role        TINYINT      NOT NULL COMMENT '0用户/1AI',
    content     TEXT         NOT NULL COMMENT '消息内容',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    is_deleted  TINYINT      NOT NULL DEFAULT 0 COMMENT '软删除',
    PRIMARY KEY (id),
    KEY idx_msg_session (session_id, is_deleted)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '备婚问答消息表';
