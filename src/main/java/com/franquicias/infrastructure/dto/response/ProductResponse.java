package com.franquicias.infrastructure.dto.response;

import com.franquicias.domain.model.Product;

public record ProductResponse(String id, String name, int stock, String branchId) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.id(), product.name(), product.stock(), product.branchId());
    }
}
