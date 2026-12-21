package com.franquicias.application.usecase;

import com.franquicias.domain.exception.MessageCode;
import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.port.BranchRepository;
import com.franquicias.domain.port.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeleteProductUseCase {

    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    public Mono<Void> execute(String branchId, String productId) {

        log.info("Iniciando eliminación de producto con ID: {} para la sucursal con ID: {}", productId, branchId);

        return branchRepository.findById(branchId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        MessageCode.BRANCH_NOT_FOUND_BY_ID, branchId)))
                .flatMap(branch -> productRepository.findById(productId))
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        MessageCode.PRODUCT_NOT_FOUND_BY_ID, productId)))
                .flatMap(product -> {
                    if (!branchId.equals(product.branchId())) {
                        return Mono.error(new ResourceNotFoundException(
                                MessageCode.PRODUCT_NOT_FOUND_BY_ID, productId));
                    }
                    return productRepository.deleteById(productId);
                });
    }
}
