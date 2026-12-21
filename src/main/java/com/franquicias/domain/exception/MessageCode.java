package com.franquicias.domain.exception;

public enum MessageCode {
    FRANCHISE_NOT_FOUND("Franquicia no encontrada"),
    FRANCHISE_NOT_FOUND_BY_ID("Franquicia no encontrada: %s"),
    BRANCH_NOT_FOUND("Sucursal no encontrada"),
    BRANCH_NOT_FOUND_BY_ID("Sucursal no encontrada: %s"),
    PRODUCT_NOT_FOUND("Producto no encontrado"),
    PRODUCT_NOT_FOUND_BY_ID("Producto no encontrado: %s"),
    NAME_REQUIRED("El nombre es obligatorio y no puede estar vacío"),
    FIELD_REQUIRED("%s es obligatorio"),
    STOCK_MUST_BE_NON_NEGATIVE("El stock no puede ser negativo"),
    INVALID_DATA("Datos inválidos"),
    UNEXPECTED_ERROR("Error interno inesperado");

    private final String template;

    MessageCode(String template) {
        this.template = template;
    }

    public String format(Object... arguments) {
        return template.formatted(arguments);
    }
}
