package com.transfer.microservice.infrastructure.web.dto;

import com.transfer.microservice.domain.model.EstadoTransferencia;
import com.transfer.microservice.domain.model.Transferencia;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferenciaResponse(
        UUID id,
        String origen,
        String destino,
        BigDecimal monto,
        String moneda,
        EstadoTransferencia estado
) {
    public static TransferenciaResponse fromDomain(Transferencia transferencia) {
        return new TransferenciaResponse(
                transferencia.id(),
                transferencia.origen(),
                transferencia.destino(),
                transferencia.monto(),
                transferencia.moneda(),
                transferencia.estado()
        );
    }
}
