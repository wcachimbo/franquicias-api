package com.franquicias.infrastructure.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Schema(description = "Solicitud para actualizar el stock de un producto")
public record StockRequest(
        @Schema(description = "Nuevo stock (valor absoluto, entero >= 0)", example = "25", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @PositiveOrZero Integer stock) {
}
