package com.transfer.microservice.domain.exception;

public class TransferenciaRechazadaNoModificableException extends RuntimeException {
    public TransferenciaRechazadaNoModificableException(String id) {
        super("La transferencia rechazada no puede modificarse. id: " + id);
    }
}
