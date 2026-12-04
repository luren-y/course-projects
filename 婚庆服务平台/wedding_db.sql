-- ============================================================
-- 婚庆服务平台数据库初始化脚本
-- MySQL 8.0 | utf8mb4 | InnoDB
-- 包含:建库、9张表、索引、初始化数据
-- 可重复执行(DROP TABLE IF EXISTS)
-- ============================================================

-- 1. 创建数据库
DROP DATABASE IF EXISTS wedding_db;
CREATE DATABASE wedding_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE wedding_db;

-- ============================================================
-- 2. sys_user 新人用户表
-- ============================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id                  BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    username            VARCHAR(50)     NOT NULL COMMENT '用户名',
    password            VARCHAR(100)    NOT NULL COMMENT 'BCrypt加密密码',
    nickname            VARCHAR(50)     DEFAULT NULL COMMENT '昵称',
    avatar              VARCHAR(255)    DEFAULT NULL COMMENT '头像(C级预留)',
    phone               VARCHAR(20)     DEFAULT NULL COMMENT '手机号(可选)',
    security_question   VARCHAR(200)    DEFAULT NULL COMMENT '密保问题',
    security_answer     VARCHAR(200)    DEFAULT NULL COMMENT '密保答案(BCrypt加密)',
    status              TINYINT         NOT NULL DEFAULT 1 COMMENT '1启用/0禁用',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    update_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted          TINYINT         NOT NULL DEFAULT 0 COMMENT '软删除:0未删除/1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '新人用户表';

-- ============================================================
-- 3. sys_admin 管理员表
-- ============================================================
DROP TABLE IF EXISTS sys_admin;
CREATE TABLE sys_admin (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    username        VARCHAR(50)     NOT NULL COMMENT '用户名',
    password        VARCHAR(100)    NOT NULL COMMENT 'BCrypt加密密码',
    nickname        VARCHAR(50)     DEFAULT NULL COMMENT '昵称',
    role            VARCHAR(20)     NOT NULL DEFAULT 'admin' COMMENT '角色',
    last_login_time DATETIME        DEFAULT NULL COMMENT '最近登录时间',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted      TINYINT         NOT NULL DEFAULT 0 COMMENT '软删除:0未删除/1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_admin_username (username)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '管理员表';

-- ============================================================
-- 4. wedding_package 婚庆套餐表
-- ============================================================
DROP TABLE IF EXISTS wedding_package;
CREATE TABLE wedding_package (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    name            VARCHAR(100)    NOT NULL COMMENT '套餐名称',
    cover           VARCHAR(255)    DEFAULT NULL COMMENT '封面图',
    images          VARCHAR(1000)   DEFAULT NULL COMMENT '图集(JSON数组字符串)',
    price           DECIMAL(10, 2)  NOT NULL COMMENT '套餐单价',
    min_guests      INT             DEFAULT NULL COMMENT '最少人数',
    max_guests      INT             DEFAULT NULL COMMENT '最多人数',
    style_tag       VARCHAR(100)    DEFAULT NULL COMMENT '风格标签(中式/西式/户外/教堂/草坪)',
    service_content TEXT            COMMENT '服务内容',
    view_count      INT             NOT NULL DEFAULT 0 COMMENT '浏览量',
    hot             INT             NOT NULL DEFAULT 0 COMMENT '热度(定时任务刷新)',
    status          TINYINT         NOT NULL DEFAULT 1 COMMENT '1上架/0下架',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted      TINYINT         NOT NULL DEFAULT 0 COMMENT '软删除:0未删除/1已删除',
    PRIMARY KEY (id),
    KEY idx_package_status (status),
    KEY idx_package_hot (hot)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '婚庆套餐表';

-- ============================================================
-- 5. wedding_case 婚礼案例表
-- ============================================================
DROP TABLE IF EXISTS wedding_case;
CREATE TABLE wedding_case (
    id          BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    title       VARCHAR(100)    NOT NULL COMMENT '案例主题',
    cover       VARCHAR(255)    DEFAULT NULL COMMENT '封面图',
    images      VARCHAR(2000)   DEFAULT NULL COMMENT '图集(JSON数组字符串)',
    description TEXT            COMMENT '案例描述',
    status      TINYINT         NOT NULL DEFAULT 0 COMMENT '1已发布/0未发布',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted  TINYINT         NOT NULL DEFAULT 0 COMMENT '软删除:0未删除/1已删除',
    PRIMARY KEY (id),
    KEY idx_case_status (status)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '婚礼案例表';

-- ============================================================
-- 6. wedding_book 预约订单表
-- ============================================================
DROP TABLE IF EXISTS wedding_book;
CREATE TABLE wedding_book (
    id           BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    book_no      VARCHAR(50)     NOT NULL COMMENT '订单号',
    user_id      BIGINT          NOT NULL COMMENT '用户ID',
    package_id   BIGINT          NOT NULL COMMENT '套餐ID',
    wedding_date DATE            NOT NULL COMMENT '婚礼日期',
    guest_count  INT             NOT NULL COMMENT '宾客人数',
    remark       VARCHAR(500)    DEFAULT NULL COMMENT '备注',
    status       TINYINT         NOT NULL DEFAULT 0 COMMENT '0待处理/1已联系/2已完成/3已取消',
    create_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    update_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted   TINYINT         NOT NULL DEFAULT 0 COMMENT '软删除:0未删除/1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_book_no (book_no),
    KEY idx_book_user_id (user_id),
    KEY idx_book_package_id (package_id),
    KEY idx_book_status (status)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '预约订单表';

-- ============================================================
-- 7. wedding_collect 收藏表
-- ============================================================
DROP TABLE IF EXISTS wedding_collect;
CREATE TABLE wedding_collect (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id      BIGINT       NOT NULL COMMENT '用户ID',
    collect_type TINYINT      NOT NULL COMMENT '1套餐/2案例',
    target_id    BIGINT       NOT NULL COMMENT '目标ID(套餐ID或案例ID)',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    is_deleted   TINYINT      NOT NULL DEFAULT 0 COMMENT '软删除:0未删除/1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_type_target (user_id, collect_type, target_id),
    KEY idx_collect_user (user_id)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '收藏表';

-- ============================================================
-- 8. wedding_knowledge 备婚知识库表
-- ============================================================
DROP TABLE IF EXISTS wedding_knowledge;
CREATE TABLE wedding_knowledge (
    id          BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    keyword     VARCHAR(200)    NOT NULL COMMENT '关键词(逗号分隔)',
    question    VARCHAR(500)    NOT NULL COMMENT '问题',
    answer      TEXT            NOT NULL COMMENT '答案',
    status      TINYINT         NOT NULL DEFAULT 1 COMMENT '1启用/0禁用',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted  TINYINT         NOT NULL DEFAULT 0 COMMENT '软删除:0未删除/1已删除',
    PRIMARY KEY (id),
    KEY idx_knowledge_status (status)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '备婚知识库表';

-- ============================================================
-- 9. sys_log 操作审计日志表(只增不改不删,无update_time/is_deleted)
-- ============================================================
DROP TABLE IF EXISTS sys_log;
CREATE TABLE sys_log (
    id          BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    admin_id    BIGINT          NOT NULL COMMENT '管理员ID',
    username    VARCHAR(50)     DEFAULT NULL COMMENT '管理员用户名',
    operation   VARCHAR(200)    DEFAULT NULL COMMENT '操作描述',
    method      VARCHAR(200)    DEFAULT NULL COMMENT '请求方法(类名.方法名)',
    params      TEXT            COMMENT '请求参数(JSON)',
    ip          VARCHAR(50)     DEFAULT NULL COMMENT '操作IP',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_log_admin (admin_id),
    KEY idx_log_create_time (create_time)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '管理员操作审计日志表';

-- ============================================================
-- 10. sys_banner 首页轮播图表
-- ============================================================
DROP TABLE IF EXISTS sys_banner;
CREATE TABLE sys_banner (
    id          BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    image_url   VARCHAR(255)    NOT NULL COMMENT '图片URL',
    link_type   TINYINT         NOT NULL DEFAULT 0 COMMENT '0无链接/1套餐/2案例',
    target_id   BIGINT          DEFAULT NULL COMMENT '链接目标ID',
    sort        INT             NOT NULL DEFAULT 0 COMMENT '排序(升序)',
    status      TINYINT         NOT NULL DEFAULT 1 COMMENT '1上架/0下架',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted  TINYINT         NOT NULL DEFAULT 0 COMMENT '软删除:0未删除/1已删除',
    PRIMARY KEY (id),
    KEY idx_banner_status_sort (status, sort)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '首页轮播图表';

-- ============================================================
-- 11. 初始化数据
-- ============================================================

-- 11.1 默认管理员账号 admin / 123456(BCrypt $2a$ 前缀,已验证匹配)
-- 哈希值: $2a$10$rZjCrCK51CpSVRpQXKxXXuLeeSy..O0JkVItwyGOdoBEuCJio/ezi
INSERT INTO sys_admin (username, password, nickname, role) VALUES
('admin', '$2a$10$rZjCrCK51CpSVRpQXKxXXuLeeSy..O0JkVItwyGOdoBEuCJio/ezi', '超级管理员', 'admin');

-- 11.2 婚庆套餐样例(4个:中式/西式/户外/教堂)
INSERT INTO wedding_package (name, cover, images, price, min_guests, max_guests, style_tag, service_content, view_count, hot, status) VALUES
('龙凤呈祥·中式婚礼套餐', '/upload/demo1.jpg', '["/upload/demo1.jpg","/upload/demo2.jpg","/upload/demo3.jpg"]', 28888.00, 100, 300, '中式', '含中式婚宴布置、凤冠霞帔服饰、司仪主持、摄影摄像、婚宴舞台搭建、传统仪式流程策划', 156, 120, 1),
('浪漫唯美·西式婚礼套餐', '/upload/demo4.jpg', '["/upload/demo4.jpg","/upload/demo5.jpg","/upload/demo6.jpg"]', 32888.00, 80, 250, '西式', '含教堂仪式布置、白色花艺拱门、西式晚宴、司仪主持、摄影摄像、小提琴乐队', 210, 165, 1),
('自然清新·户外草坪婚礼套餐', '/upload/demo7.jpg', '["/upload/demo7.jpg","/upload/demo8.jpg","/upload/demo9.jpg"]', 25888.00, 50, 200, '户外', '含草坪场地布置、花艺装饰、甜品台、户外音响设备、摄影摄像、婚礼策划师全程服务', 189, 142, 1),
('典雅庄重·教堂婚礼套餐', '/upload/demo10.jpg', '["/upload/demo10.jpg","/upload/demo11.jpg","/upload/demo12.jpg"]', 36888.00, 60, 220, '教堂', '含教堂场地租用、烛台鲜花布置、唱诗班、管风琴演奏、摄影摄像、西式晚宴', 98, 76, 1);

-- 11.3 婚礼案例样例(2个)
INSERT INTO wedding_case (title, cover, images, description, status) VALUES
('《江南水乡·中式婚礼实拍》', '/upload/demo13.jpg', '["/upload/demo13.jpg","/upload/demo14.jpg","/upload/demo15.jpg"]', '一场以江南水乡为主题的中式婚礼,融入传统元素与现代设计,凤冠霞帔与红绸装饰相得益彰,全程约200位宾客见证', 1),
('《海边落日·西式婚礼实拍》', '/upload/demo16.jpg', '["/upload/demo16.jpg","/upload/demo17.jpg","/upload/demo18.jpg"]', '海边落日主题西式婚礼,白色花艺与金色余晖交织,简约浪漫,仪式后于海景露台举办晚宴', 1);

-- 11.4 备婚知识库样例(5条)
INSERT INTO wedding_knowledge (keyword, question, answer, status) VALUES
('婚礼流程,当天流程,婚礼当天', '婚礼当天流程怎么安排?', '婚礼当天流程一般分为三个阶段:①迎亲阶段(早7:00-10:00):新郎新娘化妆、接亲游戏、出门仪式;②仪式阶段(10:30-12:00):入场、交换戒指、宣誓、敬茶;③宴席阶段(12:00-15:00):婚宴用餐、敬酒、游戏互动、送客。建议提前与司仪确定时间表,预留缓冲时间。', 1),
('彩礼,习俗,礼金', '彩礼习俗有哪些讲究?', '彩礼是中国传统婚俗的重要组成部分,不同地区标准不同。常见讲究:①彩礼金额量力而行,一般由双方家庭协商;②通常以吉祥数字为主,如66666、88888;③彩礼一般由男方给女方家庭,作为对女方家庭的尊重;④部分地区会返还部分彩礼或随嫁妆带回。建议提前沟通,避免攀比。', 1),
('婚纱,选择,选购,租赁', '婚纱怎么选择?', '选择婚纱建议:①提前3-6个月开始试纱,热门款式档期紧张;②根据婚礼风格选择:中式婚礼可考虑秀禾服/龙凤褂,西式婚礼选白纱;③根据身材选择版型:A字型百搭、鱼尾型显身材、蓬蓬裙可爱;④租赁与定制权衡:租赁性价比高,定制可保留纪念;⑤试纱带婚鞋与内衣,效果更真实。', 1),
('婚宴,菜单,酒席,菜品', '婚宴菜单怎么定?', '婚宴菜单建议:①按宾客人数确定桌数,一般每桌10人;②菜品搭配:冷菜8道、热菜10-12道、主食2道、甜品1道,含荤素搭配与地方特色菜;③考虑忌口:准备素食桌或清真桌;④提前试菜,与酒店确认菜品质量;⑤酒水饮料按桌配置,红酒、白酒、饮料各适量。', 1),
('蜜月,旅行,推荐,度蜜月', '蜜月旅行去哪里好?', '蜜月旅行推荐:①国内:三亚(海边度假)、云南大理丽江(浪漫文艺)、厦门鼓浪屿(小资情调)、杭州西湖(江南风情);②出境:马尔代夫(海岛蜜月)、巴厘岛(性价比高)、日本京都(文化体验);③建议提前1-2个月预订,避开节假日高峰,根据预算选择目的地。', 1);

-- 11.5 轮播图样例(3条,链接到前3个套餐)
INSERT INTO sys_banner (image_url, link_type, target_id, sort, status) VALUES
('/upload/banner1.jpg', 1, 1, 1, 1),
('/upload/banner2.jpg', 1, 2, 2, 1),
('/upload/banner3.jpg', 1, 3, 3, 1);

-- ============================================================
-- 初始化完成,校验数据量
-- ============================================================
SELECT 'sys_admin' AS tbl, COUNT(*) AS cnt FROM sys_admin
UNION ALL SELECT 'wedding_package', COUNT(*) FROM wedding_package
UNION ALL SELECT 'wedding_case', COUNT(*) FROM wedding_case
UNION ALL SELECT 'wedding_knowledge', COUNT(*) FROM wedding_knowledge
UNION ALL SELECT 'sys_banner', COUNT(*) FROM sys_banner;
