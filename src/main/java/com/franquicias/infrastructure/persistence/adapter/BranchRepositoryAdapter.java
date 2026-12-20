package com.franquicias.infrastructure.persistence.adapter;

import com.franquicias.domain.model.Branch;
import com.franquicias.domain.port.BranchRepository;
import com.franquicias.infrastructure.persistence.document.BranchDocument;
import com.franquicias.infrastructure.persistence.repository.BranchMongoRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class BranchRepositoryAdapter implements BranchRepository {

    private final BranchMongoRepository repository;

    public BranchRepositoryAdapter(BranchMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Branch> save(Branch branch) {
        return repository.save(BranchDocument.from(branch))
                .map(BranchDocument::toDomain);
    }

    @Override
    public Mono<Branch> findById(String id) {
        return repository.findById(id)
                .map(BranchDocument::toDomain);
    }

    @Override
    public Flux<Branch> findByFranchiseId(String franchiseId) {
        return repository.findByFranchiseId(franchiseId)
                .map(BranchDocument::toDomain);
    }
}
