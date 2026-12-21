package com.franquicias.application.usecase;

import com.franquicias.domain.model.Franchise;
import com.franquicias.domain.port.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@Slf4j
@RequiredArgsConstructor
public class CreateFranchiseUseCase {

    private final FranchiseRepository repository;

    public Mono<Franchise> execute(String name) {
        log.info("Iniciando creación de franquicia con nombre: {}", name);

        return Mono.fromSupplier(() -> new Franchise(null, name))
                .flatMap(repository::save);
    }
}
