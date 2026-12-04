create table report_configs
(
    id          int auto_increment
        primary key,
    report_type varchar(50)                         not null comment '报表类型（income, expense, net, profit等）',
    config_name varchar(100)                        not null comment '配置名称',
    config_data json                                null comment '报表配置数据',
    created_at  timestamp default CURRENT_TIMESTAMP null,
    updated_at  timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP
);

