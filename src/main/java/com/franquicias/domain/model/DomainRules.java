package com.franquicias.domain.model;

import com.franquicias.domain.exception.MessageCode;

final class DomainRules {

    private DomainRules() {
    }

    static String requireName(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(MessageCode.NAME_REQUIRED.format());
        }
        return value.trim();
    }

    static String requireReference(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(MessageCode.FIELD_REQUIRED.format(fieldName));
        }
        return value.trim();
    }

    static int requireStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException(MessageCode.STOCK_MUST_BE_NON_NEGATIVE.format());
        }
        return stock;
    }
}
