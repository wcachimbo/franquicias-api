package com.franquicias.infrastructure.dto.request;

import jakarta.validation.constraints.NotBlank;

public record NameRequest(@NotBlank String name) {
}
