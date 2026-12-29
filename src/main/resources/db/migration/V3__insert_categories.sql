INSERT INTO products.category (id, nome) VALUES
    (1, 'Eletrônico'),
    (2, 'Móveis'),
    (3, 'Brinquedos');

-- Os ids foram informados manualmente: ajusta a sequence para o próximo cadastro não repetir o id 1
SELECT setval(pg_get_serial_sequence('products.category', 'id'), (SELECT MAX(id) FROM products.category));
