package com.quanta.mrp.infrastructure.persistence.mapper;

public interface DomainMapper<D, E> {
    
    D toDomain(E entity);
    
    E toEntity(D domain);
}
