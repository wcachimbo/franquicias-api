package com.franquicias.infrastructure.persistence.repository;

import com.franquicias.infrastructure.persistence.document.ProductDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductMongoRepository extends ReactiveMongoRepository<ProductDocument, String> {

    Flux<ProductDocument> findByBranchId(String branchId);

    Mono<ProductDocument> findTopByBranchIdOrderByStockDescNameAsc(String branchId);
}
