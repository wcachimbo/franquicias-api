package com.franquicias.domain.model;

final class DomainRules {

    private DomainRules() {
    }

    static String requireName(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio y no puede estar vacío");
        }
        return value.trim();
    }

    static String requireReference(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " es obligatorio");
        }
        return value.trim();
    }

    static int requireStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        return stock;
    }
}
