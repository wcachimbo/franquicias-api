package com.franquicias.domain.port;

import com.franquicias.domain.model.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductRepository {

    Mono<Product> save(Product product);

    Mono<Product> findById(String id);

    Mono<Void> deleteById(String id);

    Flux<Product> findByBranchId(String branchId);

    Mono<Product> findTopByBranchIdOrderByStockDescNameAsc(String branchId);
}
