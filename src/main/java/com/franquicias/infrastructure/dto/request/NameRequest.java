package com.franquicias.infrastructure.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Solicitud para crear o renombrar un recurso por nombre")
public record NameRequest(
        @Schema(description = "Nombre del recurso", example = "Franquicia Norte", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String name) {
}
