package com.transfer.microservice.application.port.in;

import com.transfer.microservice.domain.model.Transferencia;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public interface CrearTransferenciaUseCase {
    Mono<Transferencia> crear(String origen, String destino, BigDecimal monto, String moneda);
}
