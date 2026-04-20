package com.transfer.microservice.domain.exception;

public class TransferenciaNoEncontradaException extends RuntimeException {
    public TransferenciaNoEncontradaException(String id) {
        super("No existe una transferencia con id: " + id);
    }
}
