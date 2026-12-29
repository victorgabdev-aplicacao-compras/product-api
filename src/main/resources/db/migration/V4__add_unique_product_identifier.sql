ALTER TABLE products.product
    ADD CONSTRAINT uk_product_identifier UNIQUE (product_identifier);
