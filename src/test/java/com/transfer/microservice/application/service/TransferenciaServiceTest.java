package com.transfer.microservice.application.service;

import com.transfer.microservice.application.port.out.TransferenciaRechazadaRepositoryPort;
import com.transfer.microservice.application.port.out.TransferenciaRepositoryPort;
import com.transfer.microservice.domain.exception.TransferenciaRechazadaNoModificableException;
import com.transfer.microservice.domain.model.EstadoTransferencia;
import com.transfer.microservice.domain.model.Transferencia;
import com.transfer.microservice.domain.model.TransferenciaRechazada;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferenciaServiceTest {

    @Mock
    private TransferenciaRepositoryPort transferenciaRepository;

    @Mock
    private TransferenciaRechazadaRepositoryPort transferenciaRechazadaRepository;

    @InjectMocks
    private TransferenciaService transferenciaService;

    @Captor
    private ArgumentCaptor<TransferenciaRechazada> rechazadaCaptor;

    @Test
    void shouldCreateTransferenciaAsPendiente() {
        when(transferenciaRepository.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(transferenciaService.crear("A", "B", BigDecimal.TEN, "USD"))
                .assertNext(transferencia -> {
                    assertEquals("A", transferencia.origen());
                    assertEquals(EstadoTransferencia.PENDIENTE, transferencia.estado());
                })
                .verifyComplete();
    }

    @Test
    void shouldRejectTransferenciaAndPersistRejectedRecord() {
        UUID id = UUID.randomUUID();
        Transferencia original = new Transferencia(id, "A", "B", BigDecimal.TEN, "USD", EstadoTransferencia.PENDIENTE);
        when(transferenciaRepository.findById(id)).thenReturn(Mono.just(original));
        when(transferenciaRechazadaRepository.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        when(transferenciaRepository.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(transferenciaService.rechazar(id, "Saldo insuficiente"))
                .assertNext(transferencia -> assertEquals(EstadoTransferencia.RECHAZADA, transferencia.estado()))
                .verifyComplete();

        verify(transferenciaRechazadaRepository).save(rechazadaCaptor.capture());
        assertEquals("Saldo insuficiente", rechazadaCaptor.getValue().motivoRechazo());
    }

    @Test
    void shouldFailWhenModifyingRejectedTransferencia() {
        UUID id = UUID.randomUUID();
        Transferencia rejected = new Transferencia(id, "A", "B", BigDecimal.TEN, "USD", EstadoTransferencia.RECHAZADA);
        when(transferenciaRepository.findById(id)).thenReturn(Mono.just(rejected));

        StepVerifier.create(transferenciaService.modificar(id, "X", "Y", BigDecimal.ONE, "EUR"))
                .expectError(TransferenciaRechazadaNoModificableException.class)
                .verify();
    }
}
