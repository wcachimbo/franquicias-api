package com.franquicias.application.usecase;

import com.franquicias.domain.exception.MessageCode;
import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Product;
import com.franquicias.domain.port.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class UpdateProductStockUseCase {

    private final ProductRepository repository;


    public Mono<Product> execute(String productId, int stock) {

        log.info("Iniciando actualización del stock del producto con ID: {} a: {}", productId, stock);

        return repository.findById(productId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        MessageCode.PRODUCT_NOT_FOUND_BY_ID, productId)))
                .flatMap(existing -> repository.save(
                        new Product(existing.id(), existing.name(), stock, existing.branchId())));
    }
}
