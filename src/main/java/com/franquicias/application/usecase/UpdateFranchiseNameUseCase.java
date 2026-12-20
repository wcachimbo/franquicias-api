package com.franquicias.application.usecase;

import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Franchise;
import com.franquicias.domain.port.FranchiseRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class UpdateFranchiseNameUseCase {

    private final FranchiseRepository repository;

    public UpdateFranchiseNameUseCase(FranchiseRepository repository) {
        this.repository = repository;
    }

    public Mono<Franchise> execute(String franchiseId, String name) {
        return repository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Franquicia no encontrada: " + franchiseId)))
                .flatMap(existing -> repository.save(new Franchise(existing.id(), name)));
    }
}
