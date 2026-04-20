package com.transfer.microservice.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransferenciaRechazada(
        UUID id,
        String origen,
        String destino,
        BigDecimal monto,
        String moneda,
        EstadoTransferencia estado,
        String motivoRechazo,
        LocalDateTime fechaRechazo
) {
    public static TransferenciaRechazada fromTransferencia(Transferencia transferencia, String motivoRechazo) {
        return new TransferenciaRechazada(
                transferencia.id(),
                transferencia.origen(),
                transferencia.destino(),
                transferencia.monto(),
                transferencia.moneda(),
                EstadoTransferencia.RECHAZADA,
                motivoRechazo,
                LocalDateTime.now()
        );
    }
}
