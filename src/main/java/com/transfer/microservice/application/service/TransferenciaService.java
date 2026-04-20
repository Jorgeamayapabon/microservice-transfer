package com.transfer.microservice.application.service;

import com.transfer.microservice.application.port.in.AceptarTransferenciaUseCase;
import com.transfer.microservice.application.port.in.CrearTransferenciaUseCase;
import com.transfer.microservice.application.port.in.ModificarTransferenciaUseCase;
import com.transfer.microservice.application.port.in.RechazarTransferenciaUseCase;
import com.transfer.microservice.application.port.out.TransferenciaRechazadaRepositoryPort;
import com.transfer.microservice.application.port.out.TransferenciaRepositoryPort;
import com.transfer.microservice.domain.exception.TransferenciaNoEncontradaException;
import com.transfer.microservice.domain.model.EstadoTransferencia;
import com.transfer.microservice.domain.model.Transferencia;
import com.transfer.microservice.domain.model.TransferenciaRechazada;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class TransferenciaService implements
        CrearTransferenciaUseCase,
        AceptarTransferenciaUseCase,
        RechazarTransferenciaUseCase,
        ModificarTransferenciaUseCase {

    private final TransferenciaRepositoryPort transferenciaRepository;
    private final TransferenciaRechazadaRepositoryPort transferenciaRechazadaRepository;

    public TransferenciaService(
            TransferenciaRepositoryPort transferenciaRepository,
            TransferenciaRechazadaRepositoryPort transferenciaRechazadaRepository
    ) {
        this.transferenciaRepository = transferenciaRepository;
        this.transferenciaRechazadaRepository = transferenciaRechazadaRepository;
    }

    @Override
    public Mono<Transferencia> crear(String origen, String destino, BigDecimal monto, String moneda) {
        Transferencia transferencia = new Transferencia(
                UUID.randomUUID(),
                origen,
                destino,
                monto,
                moneda,
                EstadoTransferencia.PENDIENTE
        );
        return transferenciaRepository.save(transferencia);
    }

    @Override
    public Mono<Transferencia> aceptar(UUID id) {
        return transferenciaRepository.findById(id)
                .switchIfEmpty(Mono.error(new TransferenciaNoEncontradaException(id.toString())))
                .map(Transferencia::aceptar)
                .flatMap(transferenciaRepository::save);
    }

    @Override
    public Mono<Transferencia> rechazar(UUID id, String motivoRechazo) {
        return transferenciaRepository.findById(id)
                .switchIfEmpty(Mono.error(new TransferenciaNoEncontradaException(id.toString())))
                .flatMap(transferencia -> {
                    Transferencia transferenciaRechazada = transferencia.rechazar();
                    TransferenciaRechazada registro = TransferenciaRechazada.fromTransferencia(transferenciaRechazada, motivoRechazo);

                    return transferenciaRechazadaRepository.save(registro)
                            .then(transferenciaRepository.save(transferenciaRechazada));
                });
    }

    @Override
    public Mono<Transferencia> modificar(UUID id, String origen, String destino, BigDecimal monto, String moneda) {
        return transferenciaRepository.findById(id)
                .switchIfEmpty(Mono.error(new TransferenciaNoEncontradaException(id.toString())))
                .map(actual -> actual.modificar(origen, destino, monto, moneda))
                .flatMap(transferenciaRepository::save);
    }
}
