create table officers (
    id            bigint       not null auto_increment primary key,
    email         varchar(120) not null unique,
    password_hash varchar(100) not null,
    full_name     varchar(100) not null,
    role          varchar(20)  not null,
    active        boolean      not null
);

-- passwords for learning: Officer@123 and Manager@123
insert into officers (email, password_hash, full_name, role, active) values
('anna@nordhamn.example', '$2a$10$jZ73xEsKsLWhICvJXKkJuuK8/dnIRAV/faOd0GSIuRYacyGz3ofNC', 'Anna Lind',  'OFFICER', true),
('maja@nordhamn.example', '$2a$10$7o2E9a7d0XzBk9oO.KbzZeleDfTfzAG8syaqXp6vmw4AmBuQSXEb6', 'Maja Strand', 'MANAGER', true);
