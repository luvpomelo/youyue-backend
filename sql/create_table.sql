create table user_center.user
(
    id           bigint auto_increment comment '用户id' primary key,
    username     varchar(256)                       null comment '用户昵称',
    userAccount  varchar(256)                       null comment '登录账号',
    avatarUrl    varchar(1024)                      null comment '用户头像',
    gender       tinyint                            null comment '性别',
    userPassword varchar(512)                       not null comment '用户密码',
    phone        varchar(128)                       null comment '电话',
    email        varchar(512)                       null comment '用户邮箱',
    userStatus   int      default 0                 not null comment '用户状态',
    createTime   datetime default CURRENT_TIMESTAMP null comment '创建时间',
    updateTime   datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    idDelete     tinyint  default 0                 not null comment '是否删除',
    userRole     int      default 0                 not null comment '用户角色 0 - 普通用户 1 - 管理员',
    homeCode     varchar(512)                       null comment '家庭编号',
    tags         varchar(1024)                      null comment '标签列表(json)'
)
    comment '用户';

create table user_center.team
(
    id          bigint auto_increment comment 'id' primary key,
    name        varchar(256)                       not null comment '队伍名称',
    description varchar(1024)                      null comment '队伍描述',
    maxNum      int      default 1                 not null comment '队伍最大人数',
    expireTime  datetime                           null comment '队伍过期时间',
    userId      bigint                             null comment '队长id',
    status      int      default 0                 not null comment '0 - 公开, 1 - 私有, 2 - 加密',
    password    varchar(512)                       null comment '队伍密码',
    createTime  datetime default CURRENT_TIMESTAMP null comment '创建时间',
    updateTime  datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete    tinyint  default 0                 not null comment '是否删除'
)
    comment '队伍表';

create table user_center.user_team
(
    id          bigint auto_increment comment 'id' primary key,
    userId      bigint                             null comment '用户id',
    teamId      bigint                             null comment '队伍id',
    joinTime  datetime null comment '加入时间',
    createTime  datetime default CURRENT_TIMESTAMP null comment '创建时间',
    updateTime  datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete    tinyint  default 0                 not null comment '是否删除'
)
    comment '用户-队伍表';

create table user_center.tag
(
    id         bigint auto_increment comment 'id' primary key,
    tagName    varchar(256)                       null comment '标签名称',
    userId     bigint                             null comment '用户id',
    parentId   bigint                             null comment '父标签id',
    isParent   tinyint                            null comment '0 - 不是，1 - 父标签',
    createTime datetime default CURRENT_TIMESTAMP null comment '创建时间',
    updateTime datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    idDelete   tinyint  default 0                 not null comment '是否删除'
)
    comment '标签表';

alter table user_center.user
    add COLUMN tags varchar(1024) null comment '标签列表';

alter table user_center.user
    add COLUMN profile varchar(512) null comment '个人介绍';

insert into user_center.user
values ('1', '若水', '000',
        'https://img2.baidu.com/it/u=60179783,1533534192&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', '0',
        'faba786bf3943da9529a3a2217aceffe', '12345678912', '3215589492@qq.com', '0', '2024-12-28 17:52:48',
        '2025-06-24 18:41:52', '0', '0', '0', '[\"法语\", \"英语\"]', '我爱法语');
insert into user_center.user
values ('2', '野原新之助', '001', 'https://q9.itc.cn/q_70/images03/20240319/3a4f1b7c6675435d8d5f8248fde8ad07.png', '0',
        'faba786bf3943da9529a3a2217aceffe', '17837467765', '4576150511@qq.com', '0', '2024-12-28 18:40:32',
        '2025-06-24 18:41:52', '0', '1', '1', '[\"汉语言文学\"]', '文字的力量是伟大的');
insert into user_center.user
values ('3', '杳杳', '002',
        'https://tse1-mm.cn.bing.net/th/id/OIP-C.IUKLjH38N1VbgEakhUPZqwHaHa?w=208&h=208&c=7&r=0&o=5&dpr=1.6&pid=1.7',
        '1', '055488d195b15f178fafd9ce2f10cd0d', '25468518357', '2335623629@qq.com', '0', '2024-12-29 17:57:05',
        '2025-06-24 18:44:07', '0', '0', '2', '[\"会计\"]', '补药算错帐');
insert into user_center.user
values ('4', 'penguin', '003',
        'https://img0.baidu.com/it/u=781435481,24052815&fm=253&fmt=auto&app=120&f=JPEG?w=500&h=500', '1',
        'd40f20129603b9c286f97ae8e8af2043', '96582649244', '5523587452@qq.com', '0', '2024-12-31 13:14:15',
        '2025-06-24 18:43:40', '0', '0', '3', '[\"英语\"]', '生活是美好的');