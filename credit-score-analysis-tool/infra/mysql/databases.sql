-- One MySQL server for the laptop, but each service has its own database.
create database if not exists user_db;
create database if not exists customer_db;
create database if not exists score_db;
create database if not exists report_db;
grant all on user_db.* to 'nordhamn'@'%';
grant all on customer_db.* to 'nordhamn'@'%';
grant all on score_db.* to 'nordhamn'@'%';
grant all on report_db.* to 'nordhamn'@'%';
