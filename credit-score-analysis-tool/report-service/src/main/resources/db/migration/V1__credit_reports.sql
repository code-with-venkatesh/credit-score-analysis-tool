create table credit_reports (
    id            bigint       not null auto_increment primary key,
    request_id    char(36)     not null,
    customer_id   bigint       not null,
    score         int          not null,
    band          varchar(10)  not null,
    suggestion    varchar(200) not null,
    reasons       json         not null,
    requested_by  varchar(120) not null,
    created_at    datetime(6)  not null,
    email_sent_at datetime(6),
    constraint uk_report_request unique (request_id),
    index idx_report_customer (customer_id, id),
    index idx_report_band (band, id)
);
