package com.transfer.microservice.domain.model;

import com.transfer.microservice.domain.exception.TransferenciaRechazadaNoModificableException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferenciaTest {

    @Test
    void shouldAcceptTransferencia() {
        Transferencia transferencia = new Transferencia(
                UUID.randomUUID(), "A", "B", BigDecimal.TEN, "USD", EstadoTransferencia.PENDIENTE
        );

        Transferencia aceptada = transferencia.aceptar();

        assertEquals(EstadoTransferencia.ACEPTADA, aceptada.estado());
    }

    @Test
    void shouldRejectTransferencia() {
        Transferencia transferencia = new Transferencia(
                UUID.randomUUID(), "A", "B", BigDecimal.TEN, "USD", EstadoTransferencia.PENDIENTE
        );

        Transferencia rechazada = transferencia.rechazar();

        assertEquals(EstadoTransferencia.RECHAZADA, rechazada.estado());
    }

    @Test
    void shouldNotModifyRejectedTransferencia() {
        Transferencia transferencia = new Transferencia(
                UUID.randomUUID(), "A", "B", BigDecimal.TEN, "USD", EstadoTransferencia.RECHAZADA
        );

        assertThrows(
                TransferenciaRechazadaNoModificableException.class,
                () -> transferencia.modificar("X", "Y", BigDecimal.ONE, "EUR")
        );
    }
}
