package com.transfer.microservice.infrastructure.web;

import com.transfer.microservice.domain.exception.TransferenciaNoEncontradaException;
import com.transfer.microservice.domain.exception.TransferenciaRechazadaNoModificableException;
import com.transfer.microservice.infrastructure.web.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(TransferenciaNoEncontradaException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(TransferenciaNoEncontradaException ex) {
        return new ErrorResponse(ex.getMessage());
    }

    @ExceptionHandler(TransferenciaRechazadaNoModificableException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleConflict(TransferenciaRechazadaNoModificableException ex) {
        return new ErrorResponse(ex.getMessage());
    }
}
