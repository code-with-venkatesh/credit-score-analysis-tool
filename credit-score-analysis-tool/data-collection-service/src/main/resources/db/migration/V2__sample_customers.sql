insert into customers (id, personal_number, full_name) values
(1, 'TEST850312', 'Erik Holm'),
(2, 'TEST910725', 'Sara Nyberg'),
(3, 'TEST780903', 'Johan Ek');

-- 30 months of salary and EMI for Erik and Sara, 8 months for Johan
insert into financial_records (customer_id, type, source, amount, record_date)
with recursive months (n) as (select 1 union all select n + 1 from months where n < 30)
select 1, 'SALARY',   'BANK', 42000.00, date_sub(current_date, interval n month) from months union all
select 1, 'LOAN_EMI', 'BANK',  6500.00, date_sub(current_date, interval n month) from months union all
select 2, 'SALARY',   'BANK', 34000.00, date_sub(current_date, interval n month) from months union all
select 2, 'LOAN_EMI', 'BANK',  9000.00, date_sub(current_date, interval n month) from months union all
select 3, 'SALARY',   'BANK', 27000.00, date_sub(current_date, interval n month) from months where n in (1, 3, 6) union all
select 3, 'LOAN_EMI', 'BANK', 11000.00, date_sub(current_date, interval n month) from months where n <= 8;
