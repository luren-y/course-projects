create table farmland
(
    id                  bigint auto_increment comment '耕地ID'
        primary key,
    farmland_no         varchar(20)                          not null comment '耕地编号',
    name                varchar(100)                         not null comment '耕地名称',
    location            varchar(255)                         null comment '具体位置',
    total_area          decimal(8, 2)                        not null comment '总面积(亩)',
    cultivated_area     decimal(8, 2)                        null comment '已耕种面积(亩)',
    soil_type           varchar(50)                          null comment '土壤类型',
    ph_value            decimal(3, 1)                        null comment 'pH值',
    organic_matter      decimal(5, 2)                        null comment '有机质含量(%)',
    irrigation_facility tinyint(1) default 0                 null comment '灌溉设施',
    status              tinyint(1) default 1                 null comment '状态(1可用,0不可用)',
    create_time         datetime   default CURRENT_TIMESTAMP null comment '创建时间',
    update_time         datetime   default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint farmland_no
        unique (farmland_no)
)
    comment '耕地信息表';

create index idx_farmland_no
    on farmland (farmland_no);

create index idx_status
    on farmland (status);

