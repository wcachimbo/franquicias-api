package com.franquicias.infrastructure.persistence.adapter;

import com.franquicias.domain.model.Product;
import com.franquicias.domain.port.ProductRepository;
import com.franquicias.infrastructure.persistence.document.ProductDocument;
import com.franquicias.infrastructure.persistence.repository.ProductMongoRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class ProductRepositoryAdapter implements ProductRepository {

    private final ProductMongoRepository repository;

    public ProductRepositoryAdapter(ProductMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Product> save(Product product) {
        return repository.save(ProductDocument.from(product))
                .map(ProductDocument::toDomain);
    }

    @Override
    public Mono<Product> findById(String id) {
        return repository.findById(id)
                .map(ProductDocument::toDomain);
    }

    @Override
    public Mono<Void> deleteById(String id) {
        return repository.deleteById(id);
    }

    @Override
    public Flux<Product> findByBranchId(String branchId) {
        return repository.findByBranchId(branchId)
                .map(ProductDocument::toDomain);
    }

    @Override
    public Mono<Product> findTopByBranchIdOrderByStockDescNameAsc(String branchId) {
        return repository.findTopByBranchIdOrderByStockDescNameAsc(branchId)
                .map(ProductDocument::toDomain);
    }
}
