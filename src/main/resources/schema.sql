-- Структурный подход: таблица для JdbcTemplate (без JPA-сущности)
CREATE TABLE IF NOT EXISTS structural_contacts (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    surname    VARCHAR(100) NOT NULL DEFAULT '',
    patronymic VARCHAR(100) NOT NULL DEFAULT '',
    phone      VARCHAR(20)  NOT NULL UNIQUE
);

-- Таблица oop_contacts создаётся Hibernate (ddl-auto=update) из сущности Contact
