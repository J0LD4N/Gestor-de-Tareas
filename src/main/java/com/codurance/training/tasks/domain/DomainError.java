package com.codurance.training.tasks.domain;

/** Error de negocio: el mensaje esta pensado para mostrarse al usuario. */
public abstract class DomainError extends RuntimeException {
    protected DomainError(String message) {
        super(message);
    }
}
