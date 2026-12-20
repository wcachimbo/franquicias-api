package com.franquicias.domain.model;

public record Branch(String id, String name, String franchiseId) {

    public Branch {
        name = DomainRules.requireName(name);
        franchiseId = DomainRules.requireReference(franchiseId, "franchiseId");
    }
}
