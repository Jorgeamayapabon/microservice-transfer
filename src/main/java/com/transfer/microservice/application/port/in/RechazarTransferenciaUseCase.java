package com.transfer.microservice.application.port.in;

import com.transfer.microservice.domain.model.Transferencia;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface RechazarTransferenciaUseCase {
    Mono<Transferencia> rechazar(UUID id, String motivoRechazo);
}
