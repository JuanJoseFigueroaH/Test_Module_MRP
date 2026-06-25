package com.quanta.mrp.domain.exception;

public sealed class DomainException extends RuntimeException 
    permits ProductNotFoundException, BomItemNotFoundException, InvalidQuantityException,
            ExternalServiceException, AuthenticationException, UserAlreadyExistsException {
    
    public DomainException(String message) {
        super(message);
    }
}
