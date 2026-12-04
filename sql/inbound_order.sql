create table inbound_order
(
    id           bigint auto_increment comment '入库单ID'
        primary key,
    order_no     varchar(50)                          not null comment '入库单号',
    warehouse_id bigint                               not null comment '仓库ID',
    material_id  bigint                               not null comment '物资ID',
    batch_no     varchar(50)                          null comment '批次号',
    quantity     int                                  not null comment '入库数量',
    unit_price   decimal(10, 2)                       null comment '单价',
    total_amount decimal(15, 2)                       null comment '总金额',
    supplier     varchar(255)                         null comment '供应商',
    inbound_time datetime                             not null comment '入库时间',
    operator_id  bigint                               null comment '操作人ID',
    remarks      text                                 null comment '备注',
    status       tinyint(1) default 1                 null comment '状态(1正常,0异常)',
    create_time  datetime   default CURRENT_TIMESTAMP null comment '创建时间',
    constraint order_no
        unique (order_no),
    constraint inbound_order_ibfk_1
        foreign key (warehouse_id) references warehouse (id)
            on delete cascade,
    constraint inbound_order_ibfk_2
        foreign key (material_id) references material (id)
            on delete cascade,
    constraint inbound_order_ibfk_3
        foreign key (operator_id) references staff (id)
            on delete set null
)
    comment '入库单表';

create index idx_inbound_time
    on inbound_order (inbound_time);

create index idx_material_id
    on inbound_order (material_id);

create index idx_order_no
    on inbound_order (order_no);

create index idx_warehouse_id
    on inbound_order (warehouse_id);

create index operator_id
    on inbound_order (operator_id);

