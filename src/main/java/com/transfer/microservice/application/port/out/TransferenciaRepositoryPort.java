package com.transfer.microservice.application.port.out;

import com.transfer.microservice.domain.model.Transferencia;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface TransferenciaRepositoryPort {
    Mono<Transferencia> save(Transferencia transferencia);

    Mono<Transferencia> findById(UUID id);
}
