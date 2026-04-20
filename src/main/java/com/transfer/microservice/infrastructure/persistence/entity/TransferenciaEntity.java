package com.transfer.microservice.infrastructure.persistence.entity;

import com.transfer.microservice.domain.model.EstadoTransferencia;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Table("transferencias")
public record TransferenciaEntity(
        @Id UUID id,
        String origen,
        String destino,
        BigDecimal monto,
        String moneda,
        EstadoTransferencia estado
) {
}
