package com.franquicias.application.usecase;

import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Product;
import com.franquicias.domain.port.BranchRepository;
import com.franquicias.domain.port.ProductRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class AddProductUseCase {

    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    public AddProductUseCase(ProductRepository productRepository, BranchRepository branchRepository) {
        this.productRepository = productRepository;
        this.branchRepository = branchRepository;
    }

    public Mono<Product> execute(String branchId, String name, int stock) {
        return branchRepository.findById(branchId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Sucursal no encontrada: " + branchId)))
                .flatMap(branch -> productRepository.save(new Product(null, name, stock, branchId)));
    }
}
