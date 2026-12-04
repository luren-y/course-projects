create table material_category
(
    id            bigint auto_increment comment '分类ID'
        primary key,
    category_name varchar(100)                       not null comment '分类名称',
    parent_id     bigint                             null comment '父分类ID',
    description   text                               null comment '描述',
    sort_order    int      default 0                 null comment '排序',
    create_time   datetime default CURRENT_TIMESTAMP null comment '创建时间',
    constraint material_category_ibfk_1
        foreign key (parent_id) references material_category (id)
            on delete cascade
)
    comment '物资分类表';

create index idx_parent_id
    on material_category (parent_id);

