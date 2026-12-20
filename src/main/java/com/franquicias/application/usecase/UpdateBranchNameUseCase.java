package com.franquicias.application.usecase;

import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Branch;
import com.franquicias.domain.port.BranchRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class UpdateBranchNameUseCase {

    private final BranchRepository repository;

    public UpdateBranchNameUseCase(BranchRepository repository) {
        this.repository = repository;
    }

    public Mono<Branch> execute(String branchId, String name) {
        return repository.findById(branchId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Sucursal no encontrada: " + branchId)))
                .flatMap(existing -> repository.save(
                        new Branch(existing.id(), name, existing.franchiseId())));
    }
}
