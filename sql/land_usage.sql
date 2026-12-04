create table land_usage
(
    id               bigint auto_increment comment '记录ID'
        primary key,
    farmland_id      bigint                               not null comment '耕地ID',
    crop_id          bigint                               null comment '作物ID',
    start_date       date                                 not null comment '开始使用日期',
    end_date         date                                 null comment '结束使用日期',
    used_area        decimal(8, 2)                        null comment '使用面积(亩)',
    planting_density varchar(50)                          null comment '种植密度',
    fertilizer_used  text                                 null comment '使用肥料',
    pesticide_used   text                                 null comment '使用农药',
    yield            decimal(8, 2)                        null comment '产量(公斤)',
    status           tinyint(1) default 1                 null comment '状态(1使用中,0已结束)',
    create_time      datetime   default CURRENT_TIMESTAMP null comment '创建时间',
    constraint land_usage_ibfk_1
        foreign key (farmland_id) references farmland (id)
            on delete cascade
)
    comment '土地使用记录表';

create index idx_farmland_id
    on land_usage (farmland_id);

create index idx_start_date
    on land_usage (start_date);

