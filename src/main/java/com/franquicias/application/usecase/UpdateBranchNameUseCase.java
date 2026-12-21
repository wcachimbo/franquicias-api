package com.franquicias.application.usecase;

import com.franquicias.domain.exception.MessageCode;
import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Branch;
import com.franquicias.domain.port.BranchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class UpdateBranchNameUseCase {

    private final BranchRepository repository;

    public Mono<Branch> execute(String branchId, String name) {

        log.info("Iniciando actualización del nombre de la sucursal con ID: {} a: {}", branchId, name);

        return repository.findById(branchId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        MessageCode.BRANCH_NOT_FOUND_BY_ID, branchId)))
                .flatMap(existing -> repository.save(
                        new Branch(existing.id(), name, existing.franchiseId())));
    }
}
