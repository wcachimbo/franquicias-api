package com.franquicias.application.usecase;

import com.franquicias.domain.exception.MessageCode;
import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Franchise;
import com.franquicias.domain.port.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class UpdateFranchiseNameUseCase {

    private final FranchiseRepository repository;

    public Mono<Franchise> execute(String franchiseId, String name) {

        log.info("Iniciando actualización del nombre de la franquicia con ID: {} a: {}", franchiseId, name);

        return repository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        MessageCode.FRANCHISE_NOT_FOUND_BY_ID, franchiseId)))
                .flatMap(existing -> repository.save(new Franchise(existing.id(), name)));
    }
}
