create table material
(
    id                bigint auto_increment comment '物资ID'
        primary key,
    material_no       varchar(50)                        not null comment '物资编号',
    material_name     varchar(100)                       not null comment '物资名称',
    category_id       bigint                             not null comment '分类ID',
    specification     varchar(255)                       null comment '规格型号',
    unit              varchar(20)                        not null comment '单位',
    supplier          varchar(255)                       null comment '供应商',
    supplier_contact  varchar(50)                        null comment '供应商联系方式',
    safe_stock        int      default 0                 null comment '安全库存',
    shelf_life        int                                null comment '保质期(天)',
    storage_condition varchar(100)                       null comment '存储条件',
    description       text                               null comment '描述',
    create_time       datetime default CURRENT_TIMESTAMP null comment '创建时间',
    update_time       datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint material_no
        unique (material_no),
    constraint material_ibfk_1
        foreign key (category_id) references material_category (id)
            on delete cascade
)
    comment '物资信息表';

create index idx_category_id
    on material (category_id);

create index idx_material_no
    on material (material_no);

