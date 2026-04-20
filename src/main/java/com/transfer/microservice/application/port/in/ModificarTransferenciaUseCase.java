package com.transfer.microservice.application.port.in;

import com.transfer.microservice.domain.model.Transferencia;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.UUID;

public interface ModificarTransferenciaUseCase {
    Mono<Transferencia> modificar(UUID id, String origen, String destino, BigDecimal monto, String moneda);
}
