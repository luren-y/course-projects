create table users
(
    uid         int auto_increment comment '用户唯一标识'
        primary key,
    username    varchar(50)                         not null comment '用户名',
    password    varchar(255)                        not null comment '密码（加密后）',
    email       varchar(100)                        null comment '邮箱',
    create_time timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    constraint email
        unique (email),
    constraint username
        unique (username)
)
    comment '用户表';

