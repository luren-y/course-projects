create table staff
(
    id          bigint auto_increment comment '员工ID'
        primary key,
    staff_no    varchar(20)                          not null comment '员工编号',
    name        varchar(50)                          not null comment '员工姓名',
    gender      tinyint(1)                           null comment '性别(0女,1男)',
    phone       varchar(20)                          null comment '联系电话',
    id_card     varchar(18)                          null comment '身份证号',
    position    varchar(50)                          null comment '职位',
    department  varchar(50)                          null comment '部门',
    hire_date   date                                 null comment '入职日期',
    salary      decimal(10, 2)                       null comment '基本工资',
    status      tinyint(1) default 1                 null comment '状态(1在职,0离职)',
    create_time datetime   default CURRENT_TIMESTAMP null comment '创建时间',
    update_time datetime   default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint staff_no
        unique (staff_no)
)
    comment '员工信息表';

create index idx_department
    on staff (department);

create index idx_staff_no
    on staff (staff_no);

create index idx_status
    on staff (status);

