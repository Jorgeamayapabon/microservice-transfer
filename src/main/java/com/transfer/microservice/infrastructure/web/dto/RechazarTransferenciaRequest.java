package com.transfer.microservice.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record RechazarTransferenciaRequest(@NotBlank String motivoRechazo) {
}
