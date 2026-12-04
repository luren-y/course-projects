create table warehouse
(
    id                bigint auto_increment comment '仓库ID'
        primary key,
    warehouse_no      varchar(20)                          not null comment '仓库编号',
    warehouse_name    varchar(100)                         not null comment '仓库名称',
    location          varchar(255)                         null comment '仓库位置',
    area              decimal(8, 2)                        null comment '仓库面积(㎡)',
    administrator     varchar(50)                          null comment '管理员',
    phone             varchar(20)                          null comment '联系方式',
    storage_condition varchar(100)                         null comment '存储条件',
    status            tinyint(1) default 1                 null comment '状态(1启用,0停用)',
    create_time       datetime   default CURRENT_TIMESTAMP null comment '创建时间',
    update_time       datetime   default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint warehouse_no
        unique (warehouse_no)
)
    comment '仓库信息表';

create index idx_status
    on warehouse (status);

create index idx_warehouse_no
    on warehouse (warehouse_no);

