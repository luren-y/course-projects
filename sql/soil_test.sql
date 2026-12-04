create table soil_test
(
    id              bigint auto_increment comment '检测ID'
        primary key,
    farmland_id     bigint                             not null comment '耕地ID',
    test_date       date                               not null comment '检测日期',
    tester          varchar(50)                        null comment '检测人员',
    ph_value        decimal(3, 1)                      null comment 'pH值',
    nitrogen        decimal(5, 2)                      null comment '氮含量(mg/kg)',
    phosphorus      decimal(5, 2)                      null comment '磷含量(mg/kg)',
    potassium       decimal(5, 2)                      null comment '钾含量(mg/kg)',
    organic_matter  decimal(5, 2)                      null comment '有机质含量(%)',
    recommendations text                               null comment '改良建议',
    test_report     varchar(255)                       null comment '检测报告文件路径',
    create_time     datetime default CURRENT_TIMESTAMP null comment '创建时间',
    constraint soil_test_ibfk_1
        foreign key (farmland_id) references farmland (id)
            on delete cascade
)
    comment '土壤检测记录表';

create index idx_farmland_id
    on soil_test (farmland_id);

create index idx_test_date
    on soil_test (test_date);

