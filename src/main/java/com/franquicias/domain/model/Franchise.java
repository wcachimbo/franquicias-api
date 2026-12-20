package com.franquicias.domain.model;

public record Franchise(String id, String name) {

    public Franchise {
        name = DomainRules.requireName(name);
    }
}
