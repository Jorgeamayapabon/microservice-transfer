package com.transfer.microservice.infrastructure.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ModificarTransferenciaRequest(
        @NotBlank String origen,
        @NotBlank String destino,
        @NotNull @DecimalMin(value = "0.01") BigDecimal monto,
        @NotBlank String moneda
) {
}
