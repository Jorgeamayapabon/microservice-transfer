package com.transfer.microservice.infrastructure.persistence.adapter;

import com.transfer.microservice.application.port.out.TransferenciaRechazadaRepositoryPort;
import com.transfer.microservice.application.port.out.TransferenciaRepositoryPort;
import com.transfer.microservice.domain.model.Transferencia;
import com.transfer.microservice.domain.model.TransferenciaRechazada;
import com.transfer.microservice.infrastructure.persistence.entity.TransferenciaEntity;
import com.transfer.microservice.infrastructure.persistence.entity.TransferenciaRechazadaEntity;
import com.transfer.microservice.infrastructure.persistence.repository.TransferenciaR2dbcRepository;
import com.transfer.microservice.infrastructure.persistence.repository.TransferenciaRechazadaR2dbcRepository;
import org.springframework.stereotype.Component;
import org.springframework.r2dbc.core.DatabaseClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class TransferenciaRepositoryAdapter implements TransferenciaRepositoryPort, TransferenciaRechazadaRepositoryPort {

    private final TransferenciaR2dbcRepository transferenciaRepository;
    private final TransferenciaRechazadaR2dbcRepository transferenciaRechazadaRepository;
    private final DatabaseClient databaseClient;

    public TransferenciaRepositoryAdapter(
            TransferenciaR2dbcRepository transferenciaRepository,
            TransferenciaRechazadaR2dbcRepository transferenciaRechazadaRepository,
            DatabaseClient databaseClient
    ) {
        this.transferenciaRepository = transferenciaRepository;
        this.transferenciaRechazadaRepository = transferenciaRechazadaRepository;
        this.databaseClient = databaseClient;
    }

    @Override
    public Mono<Transferencia> save(Transferencia transferencia) {
        return databaseClient.sql("""
                INSERT INTO transferencias (id, origen, destino, monto, moneda, estado)
                VALUES (:id, :origen, :destino, :monto, :moneda, :estado)
                ON CONFLICT (id) DO UPDATE SET
                  origen = EXCLUDED.origen,
                  destino = EXCLUDED.destino,
                  monto = EXCLUDED.monto,
                  moneda = EXCLUDED.moneda,
                  estado = EXCLUDED.estado
                RETURNING id, origen, destino, monto, moneda, estado
                """)
                .bind("id", transferencia.id())
                .bind("origen", transferencia.origen())
                .bind("destino", transferencia.destino())
                .bind("monto", transferencia.monto())
                .bind("moneda", transferencia.moneda())
                .bind("estado", transferencia.estado().name())
                .map((row, metadata) -> new Transferencia(
                        row.get("id", UUID.class),
                        row.get("origen", String.class),
                        row.get("destino", String.class),
                        row.get("monto", BigDecimal.class),
                        row.get("moneda", String.class),
                        Enum.valueOf(com.transfer.microservice.domain.model.EstadoTransferencia.class, row.get("estado", String.class))
                ))
                .one();
    }

    @Override
    public Mono<Transferencia> findById(UUID id) {
        return transferenciaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Mono<TransferenciaRechazada> save(TransferenciaRechazada transferenciaRechazada) {
        return databaseClient.sql("""
                INSERT INTO transferencias_rechazadas (id, origen, destino, monto, moneda, estado, motivo_rechazo, fecha_rechazo)
                VALUES (:id, :origen, :destino, :monto, :moneda, :estado, :motivoRechazo, :fechaRechazo)
                ON CONFLICT (id) DO UPDATE SET
                  origen = EXCLUDED.origen,
                  destino = EXCLUDED.destino,
                  monto = EXCLUDED.monto,
                  moneda = EXCLUDED.moneda,
                  estado = EXCLUDED.estado,
                  motivo_rechazo = EXCLUDED.motivo_rechazo,
                  fecha_rechazo = EXCLUDED.fecha_rechazo
                RETURNING id, origen, destino, monto, moneda, estado, motivo_rechazo, fecha_rechazo
                """)
                .bind("id", transferenciaRechazada.id())
                .bind("origen", transferenciaRechazada.origen())
                .bind("destino", transferenciaRechazada.destino())
                .bind("monto", transferenciaRechazada.monto())
                .bind("moneda", transferenciaRechazada.moneda())
                .bind("estado", transferenciaRechazada.estado().name())
                .bind("motivoRechazo", transferenciaRechazada.motivoRechazo())
                .bind("fechaRechazo", transferenciaRechazada.fechaRechazo())
                .map((row, metadata) -> new TransferenciaRechazada(
                        row.get("id", UUID.class),
                        row.get("origen", String.class),
                        row.get("destino", String.class),
                        row.get("monto", BigDecimal.class),
                        row.get("moneda", String.class),
                        Enum.valueOf(com.transfer.microservice.domain.model.EstadoTransferencia.class, row.get("estado", String.class)),
                        row.get("motivo_rechazo", String.class),
                        row.get("fecha_rechazo", LocalDateTime.class)
                ))
                .one();
    }

    private TransferenciaEntity toEntity(Transferencia transferencia) {
        return new TransferenciaEntity(
                transferencia.id(),
                transferencia.origen(),
                transferencia.destino(),
                transferencia.monto(),
                transferencia.moneda(),
                transferencia.estado()
        );
    }

    private Transferencia toDomain(TransferenciaEntity entity) {
        return new Transferencia(
                entity.id(),
                entity.origen(),
                entity.destino(),
                entity.monto(),
                entity.moneda(),
                entity.estado()
        );
    }

    private TransferenciaRechazadaEntity toEntity(TransferenciaRechazada transferenciaRechazada) {
        return new TransferenciaRechazadaEntity(
                transferenciaRechazada.id(),
                transferenciaRechazada.origen(),
                transferenciaRechazada.destino(),
                transferenciaRechazada.monto(),
                transferenciaRechazada.moneda(),
                transferenciaRechazada.estado(),
                transferenciaRechazada.motivoRechazo(),
                transferenciaRechazada.fechaRechazo()
        );
    }

    private TransferenciaRechazada toDomain(TransferenciaRechazadaEntity entity) {
        return new TransferenciaRechazada(
                entity.id(),
                entity.origen(),
                entity.destino(),
                entity.monto(),
                entity.moneda(),
                entity.estado(),
                entity.motivoRechazo(),
                entity.fechaRechazo()
        );
    }
}
