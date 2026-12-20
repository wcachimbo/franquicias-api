package com.franquicias.domain.model;

public record Product(String id, String name, int stock, String branchId) {

    public Product {
        name = DomainRules.requireName(name);
        stock = DomainRules.requireStock(stock);
        branchId = DomainRules.requireReference(branchId, "branchId");
    }
}
