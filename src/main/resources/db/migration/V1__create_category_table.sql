create schema if not exists products;

CREATE TABLE products.category (
    id    BIGSERIAL    PRIMARY KEY,
    nome  VARCHAR(100) NOT NULL
);
