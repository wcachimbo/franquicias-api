package com.franquicias.infrastructure.persistence.adapter;

import com.franquicias.domain.model.Franchise;
import com.franquicias.domain.port.FranchiseRepository;
import com.franquicias.infrastructure.persistence.document.FranchiseDocument;
import com.franquicias.infrastructure.persistence.repository.FranchiseMongoRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class FranchiseRepositoryAdapter implements FranchiseRepository {

    private final FranchiseMongoRepository repository;

    public FranchiseRepositoryAdapter(FranchiseMongoRepository repository) {
        this.repository = repository;
    }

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
