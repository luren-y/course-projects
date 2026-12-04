create table finance_records
(
    id          varchar(32)                         not null comment '记录ID，如F2023001'
        primary key,
    type        enum ('收入', '支出')               not null comment '记录类型',
    category    varchar(50)                         not null comment '分类（销售收入、设备采购等）',
    amount      decimal(15, 2)                      not null comment '金额',
    record_date date                                null comment '记录日期',
    remark      text                                null comment '备注',
    created_at  timestamp default CURRENT_TIMESTAMP null,
    updated_at  timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP
);

