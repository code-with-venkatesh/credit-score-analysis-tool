create table credit_scores (
    id               bigint      not null auto_increment primary key,
    request_id       char(36)    not null,
    customer_id      bigint      not null,
    score            int         not null,
    band             varchar(10) not null,
    reasons          json        not null,
    bureau_data_used boolean     not null,
    calculated_at    datetime(6) not null,
    constraint uk_score_request unique (request_id),     -- one credit check gives one score
    index idx_score_customer (customer_id, id)
);
