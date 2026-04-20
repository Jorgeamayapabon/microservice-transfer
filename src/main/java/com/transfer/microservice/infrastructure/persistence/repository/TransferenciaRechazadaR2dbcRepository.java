package com.transfer.microservice.infrastructure.persistence.repository;

import com.transfer.microservice.infrastructure.persistence.entity.TransferenciaRechazadaEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface TransferenciaRechazadaR2dbcRepository extends ReactiveCrudRepository<TransferenciaRechazadaEntity, UUID> {
}
