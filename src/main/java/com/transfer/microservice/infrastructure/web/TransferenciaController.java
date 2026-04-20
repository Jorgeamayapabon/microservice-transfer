package com.transfer.microservice.infrastructure.web;

import com.transfer.microservice.application.port.in.AceptarTransferenciaUseCase;
import com.transfer.microservice.application.port.in.CrearTransferenciaUseCase;
import com.transfer.microservice.application.port.in.ModificarTransferenciaUseCase;
import com.transfer.microservice.application.port.in.RechazarTransferenciaUseCase;
import com.transfer.microservice.infrastructure.web.dto.CrearTransferenciaRequest;
import com.transfer.microservice.infrastructure.web.dto.ModificarTransferenciaRequest;
import com.transfer.microservice.infrastructure.web.dto.RechazarTransferenciaRequest;
import com.transfer.microservice.infrastructure.web.dto.TransferenciaResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Validated
@RestController
@RequestMapping("/transferencias")
public class TransferenciaController {

    private final CrearTransferenciaUseCase crearTransferenciaUseCase;
    private final AceptarTransferenciaUseCase aceptarTransferenciaUseCase;
    private final RechazarTransferenciaUseCase rechazarTransferenciaUseCase;
    private final ModificarTransferenciaUseCase modificarTransferenciaUseCase;

    public TransferenciaController(
            CrearTransferenciaUseCase crearTransferenciaUseCase,
            AceptarTransferenciaUseCase aceptarTransferenciaUseCase,
            RechazarTransferenciaUseCase rechazarTransferenciaUseCase,
            ModificarTransferenciaUseCase modificarTransferenciaUseCase
    ) {
        this.crearTransferenciaUseCase = crearTransferenciaUseCase;
        this.aceptarTransferenciaUseCase = aceptarTransferenciaUseCase;
        this.rechazarTransferenciaUseCase = rechazarTransferenciaUseCase;
        this.modificarTransferenciaUseCase = modificarTransferenciaUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<TransferenciaResponse> crear(@Valid @RequestBody CrearTransferenciaRequest request) {
        return crearTransferenciaUseCase.crear(request.origen(), request.destino(), request.monto(), request.moneda())
                .map(TransferenciaResponse::fromDomain);
    }

    @PatchMapping("/{id}/aceptar")
    public Mono<TransferenciaResponse> aceptar(@PathVariable UUID id) {
        return aceptarTransferenciaUseCase.aceptar(id).map(TransferenciaResponse::fromDomain);
    }

    @PatchMapping("/{id}/rechazar")
    public Mono<TransferenciaResponse> rechazar(
            @PathVariable UUID id,
            @Valid @RequestBody RechazarTransferenciaRequest request
    ) {
        return rechazarTransferenciaUseCase.rechazar(id, request.motivoRechazo())
                .map(TransferenciaResponse::fromDomain);
    }

    @PutMapping("/{id}")
    public Mono<TransferenciaResponse> modificar(
            @PathVariable UUID id,
            @Valid @RequestBody ModificarTransferenciaRequest request
    ) {
        return modificarTransferenciaUseCase.modificar(id, request.origen(), request.destino(), request.monto(), request.moneda())
                .map(TransferenciaResponse::fromDomain);
    }
}
