create table customers (
    id              bigint       not null auto_increment primary key,
    personal_number varchar(20)  not null unique,
    full_name       varchar(100) not null
);

create table financial_records (
    id          bigint         not null auto_increment primary key,
    customer_id bigint         not null,
    type        varchar(20)    not null,
    source      varchar(10)    not null,
    amount      decimal(12, 2) not null,
    record_date date           not null,
    constraint fk_record_customer foreign key (customer_id) references customers (id),
    index idx_record_customer (customer_id, record_date)
);

create table outbox_events (
    id          bigint       not null auto_increment primary key,
    topic       varchar(100) not null,
    message_key varchar(100) not null,
    payload     longtext     not null,
    created_at  datetime(6)  not null,
    sent_at     datetime(6),
    index idx_outbox_unsent (sent_at, id)
);
