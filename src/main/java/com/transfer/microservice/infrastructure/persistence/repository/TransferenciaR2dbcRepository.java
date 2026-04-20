package com.transfer.microservice.infrastructure.persistence.repository;

import com.transfer.microservice.infrastructure.persistence.entity.TransferenciaEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface TransferenciaR2dbcRepository extends ReactiveCrudRepository<TransferenciaEntity, UUID> {
}
