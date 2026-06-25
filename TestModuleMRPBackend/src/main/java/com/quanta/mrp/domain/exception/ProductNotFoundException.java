package com.quanta.mrp.domain.exception;

public final class ProductNotFoundException extends DomainException {
    
    public ProductNotFoundException(Long productId) {
        super("Product not found with id: " + productId);
    }
}
