package com.quanta.mrp.domain.exception;

public final class UserAlreadyExistsException extends DomainException {
    
    public UserAlreadyExistsException(String email) {
        super("El usuario con correo " + email + " ya existe");
    }
}
