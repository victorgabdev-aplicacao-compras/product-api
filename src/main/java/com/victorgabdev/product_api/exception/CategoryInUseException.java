package com.victorgabdev.product_api.exception;

public class CategoryInUseException extends RuntimeException {
    public CategoryInUseException(Long id) {
        super("A categoria %d possui produtos e não pode ser excluída".formatted(id));
    }
}
