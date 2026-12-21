package com.franquicias.application.usecase;

import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Product;
import com.franquicias.domain.port.ProductRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class UpdateProductStockUseCase {

    private final ProductRepository repository;

    public UpdateProductStockUseCase(ProductRepository repository) {
        this.repository = repository;
    }

    public Mono<Product> execute(String productId, int stock) {
        return repository.findById(productId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Producto no encontrado: " + productId)))
                .flatMap(existing -> repository.save(
                        new Product(existing.id(), existing.name(), stock, existing.branchId())));
    }
}
