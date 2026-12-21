package com.franquicias.application.usecase;

import com.franquicias.domain.exception.MessageCode;
import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Branch;
import com.franquicias.domain.port.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class UpdateBranchNameUseCase {

    private final BranchRepository repository;

    public Mono<Branch> execute(String branchId, String name) {
        return repository.findById(branchId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        MessageCode.BRANCH_NOT_FOUND_BY_ID, branchId)))
                .flatMap(existing -> repository.save(
                        new Branch(existing.id(), name, existing.franchiseId())));
    }
}
