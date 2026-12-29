package com.victorgabdev.product_api.exception;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long id) {
        super("Produto não encontrado: " + id);
    }

    public ProductNotFoundException(String productIdentifier) {
        super("Produto não encontrado para o identificador: " + productIdentifier);
    }
}
