package com.franquicias.infrastructure.persistence.adapter;

import com.franquicias.domain.model.Franchise;
import com.franquicias.domain.port.FranchiseRepository;
import com.franquicias.infrastructure.persistence.document.FranchiseDocument;
import com.franquicias.infrastructure.persistence.repository.FranchiseMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class FranchiseRepositoryAdapter implements FranchiseRepository {

    private final FranchiseMongoRepository repository;

    @Override
    public Mono<Franchise> save(Franchise franchise) {
        return repository.save(FranchiseDocument.from(franchise))
                .map(FranchiseDocument::toDomain);
    }

    @Override
    public Mono<Franchise> findById(String id) {
        return repository.findById(id)
                .map(FranchiseDocument::toDomain);
    }
}
