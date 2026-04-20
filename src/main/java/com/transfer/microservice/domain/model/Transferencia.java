package com.transfer.microservice.domain.model;

import com.transfer.microservice.domain.exception.TransferenciaRechazadaNoModificableException;

import java.math.BigDecimal;
import java.util.UUID;

public record Transferencia(
        UUID id,
        String origen,
        String destino,
        BigDecimal monto,
        String moneda,
        EstadoTransferencia estado
) {
    public Transferencia aceptar() {
        return new Transferencia(id, origen, destino, monto, moneda, EstadoTransferencia.ACEPTADA);
    }

    public Transferencia rechazar() {
        return new Transferencia(id, origen, destino, monto, moneda, EstadoTransferencia.RECHAZADA);
    }

    public Transferencia modificar(String nuevoOrigen, String nuevoDestino, BigDecimal nuevoMonto, String nuevaMoneda) {
        if (estado == EstadoTransferencia.RECHAZADA) {
            throw new TransferenciaRechazadaNoModificableException(id.toString());
        }
        return new Transferencia(id, nuevoOrigen, nuevoDestino, nuevoMonto, nuevaMoneda, estado);
    }
}
