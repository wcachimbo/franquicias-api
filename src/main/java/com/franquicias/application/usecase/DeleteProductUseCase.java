package com.franquicias.application.usecase;

import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.port.BranchRepository;
import com.franquicias.domain.port.ProductRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class DeleteProductUseCase {

    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    public DeleteProductUseCase(ProductRepository productRepository, BranchRepository branchRepository) {
        this.productRepository = productRepository;
        this.branchRepository = branchRepository;
    }

    public Mono<Void> execute(String branchId, String productId) {
        return branchRepository.findById(branchId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Sucursal no encontrada: " + branchId)))
                .flatMap(branch -> productRepository.findById(productId))
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Producto no encontrado: " + productId)))
                .flatMap(product -> {
                    if (!branchId.equals(product.branchId())) {
                        return Mono.error(new ResourceNotFoundException(
                                "Producto no encontrado: " + productId));
                    }
                    return productRepository.deleteById(productId);
                });
    }
}
