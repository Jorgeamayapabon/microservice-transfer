package com.transfer.microservice.application.port.out;

import com.transfer.microservice.domain.model.TransferenciaRechazada;
import reactor.core.publisher.Mono;

public interface TransferenciaRechazadaRepositoryPort {
    Mono<TransferenciaRechazada> save(TransferenciaRechazada transferenciaRechazada);
}
