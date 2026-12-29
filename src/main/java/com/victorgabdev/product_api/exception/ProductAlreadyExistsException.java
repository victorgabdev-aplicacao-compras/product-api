package com.victorgabdev.product_api.exception;

public class ProductAlreadyExistsException extends RuntimeException {
    public ProductAlreadyExistsException(String productIdentifier) {
        super("Já existe um produto com o identificador: " + productIdentifier);
    }
}
