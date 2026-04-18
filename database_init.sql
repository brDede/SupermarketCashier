create table products
(
    product_id   varchar(20)                              not null comment '商品编号'
        primary key,
    product_name varchar(100)                             not null comment '商品名称',
    price        decimal(10, 2) default 0.00              not null comment '单价',
    stock        int            default 0                 not null comment '库存数量',
    category     varchar(50)                              null comment '商品类别',
    create_time  timestamp      default CURRENT_TIMESTAMP null comment '创建时间',
    update_time  timestamp      default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间'
)
    charset = utf8mb4;

create index idx_category
    on products (category);

create index idx_name
    on products (product_name);

create table sales
(
    sale_id      int auto_increment comment '销售记录ID'
        primary key,
    total_amount decimal(10, 2)                      not null comment '总金额',
    cashier_id   varchar(50)                         not null comment '收银员ID',
    sale_time    timestamp default CURRENT_TIMESTAMP null comment '销售时间'
)
    comment '销售记录表' charset = utf8mb4;

create table sale_details
(
    detail_id  int auto_increment comment '明细ID'
        primary key,
    sale_id    int            not null comment '销售记录ID（关联sales表）',
    product_id varchar(50)    not null comment '商品编号（关联products表）',
    quantity   int            not null comment '销售数量',
    unit_price decimal(10, 2) not null comment '单价',
    subtotal   decimal(10, 2) not null comment '小计金额',
    constraint sale_details_ibfk_1
        foreign key (sale_id) references sales (sale_id)
            on delete cascade,
    constraint sale_details_ibfk_2
        foreign key (product_id) references products (product_id)
)
    comment '销售明细表' charset = utf8mb4;

create index product_id
    on sale_details (product_id);

create index sale_id
    on sale_details (sale_id);

