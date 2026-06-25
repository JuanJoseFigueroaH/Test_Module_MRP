package com.quanta.mrp.domain.exception;

public final class BomItemNotFoundException extends DomainException {
    
    public BomItemNotFoundException(Long bomItemId) {
        super("BOM item not found with id: " + bomItemId);
    }
}
