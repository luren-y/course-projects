create table budgets
(
    id            int auto_increment comment '预算ID'
        primary key,
    budget_name   varchar(100)                             not null comment '预算名称',
    budget_year   int                                      not null comment '预算年度',
    budget_month  tinyint unsigned                         null comment '预算月份（1-12，NULL表示全年）',
    category      varchar(50)                              not null comment '预算类别',
    budget_amount decimal(15, 2)                           not null comment '预算金额',
    actual_amount decimal(15, 2) default 0.00              null comment '实际金额',
    status        tinyint        default 1                 null comment '状态（1-有效，0-无效）',
    created_at    timestamp      default CURRENT_TIMESTAMP null,
    updated_at    timestamp      default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP
);

