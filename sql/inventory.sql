create table inventory
(
    id              bigint auto_increment comment '库存ID'
        primary key,
    material_id     bigint                             not null comment '物资ID',
    warehouse_id    bigint                             not null comment '仓库ID',
    batch_no        varchar(50)                        null comment '批次号',
    production_date date                               null comment '生产日期',
    expiry_date     date                               null comment '过期日期',
    quantity        int                                not null comment '当前数量',
    cost_price      decimal(10, 2)                     null comment '成本单价',
    total_value     decimal(15, 2)                     null comment '总价值',
    stock_position  varchar(100)                       null comment '库位',
    create_time     datetime default CURRENT_TIMESTAMP null comment '创建时间',
    update_time     datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint uk_material_warehouse_batch
        unique (material_id, warehouse_id, batch_no),
    constraint inventory_ibfk_1
        foreign key (material_id) references material (id)
            on delete cascade,
    constraint inventory_ibfk_2
        foreign key (warehouse_id) references warehouse (id)
            on delete cascade
)
    comment '库存表';

create index idx_batch_no
    on inventory (batch_no);

create index idx_expiry_date
    on inventory (expiry_date);

create index idx_material_id
    on inventory (material_id);

create index idx_warehouse_id
    on inventory (warehouse_id);

