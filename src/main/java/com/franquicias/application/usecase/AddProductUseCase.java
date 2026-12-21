package com.franquicias.application.usecase;

import com.franquicias.domain.exception.MessageCode;
import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Product;
import com.franquicias.domain.port.BranchRepository;
import com.franquicias.domain.port.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class AddProductUseCase {

    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    public Mono<Product> execute(String branchId, String name, int stock) {

        log.info("Iniciando creación de producto con nombre: {} para la sucursal con ID: {}", name, branchId);

        return branchRepository.findById(branchId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        MessageCode.BRANCH_NOT_FOUND_BY_ID, branchId)))
                .flatMap(branch -> productRepository.save(new Product(null, name, stock, branchId)));
    }
}
