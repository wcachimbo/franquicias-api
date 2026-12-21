package com.franquicias.infrastructure.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Schema(description = "Solicitud para crear un producto")
public record ProductRequest(
        @Schema(description = "Nombre del producto", example = "Laptop", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String name,
        @Schema(description = "Stock inicial del producto (entero >= 0)", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @PositiveOrZero Integer stock) {
}
