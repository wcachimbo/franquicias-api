package com.franquicias.application.usecase;

import com.franquicias.domain.exception.MessageCode;
import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Branch;
import com.franquicias.domain.port.BranchRepository;
import com.franquicias.domain.port.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class AddBranchUseCase {

    private final BranchRepository branchRepository;
    private final FranchiseRepository franchiseRepository;


    public Mono<Branch> execute(String franchiseId, String name) {

        log.info("Iniciando creación de sucursal con nombre: {} para la franquicia con ID: {}", name, franchiseId);

        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        MessageCode.FRANCHISE_NOT_FOUND_BY_ID, franchiseId)))
                .flatMap(franchise -> branchRepository.save(new Branch(null, name, franchiseId)));
    }
}
