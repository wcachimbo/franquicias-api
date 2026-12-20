package com.franquicias.application.usecase;

import com.franquicias.domain.model.Franchise;
import com.franquicias.domain.port.FranchiseRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class CreateFranchiseUseCase {

    private final FranchiseRepository repository;

    public CreateFranchiseUseCase(FranchiseRepository repository) {
        this.repository = repository;
    }

    public Mono<Franchise> execute(String name) {
        return Mono.fromSupplier(() -> new Franchise(null, name))
                .flatMap(repository::save);
    }
}
