CREATE TABLE products.product (
    id                 BIGSERIAL      PRIMARY KEY,
    product_identifier VARCHAR        NOT NULL,
    nome               VARCHAR(100)   NOT NULL,
    preco              NUMERIC(10, 2) NOT NULL,
    descricao          VARCHAR(255)   NOT NULL,
    category_id        BIGINT         NOT NULL,
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES products.category (id)
);
