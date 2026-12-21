package com.franquicias.application.usecase;

import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.TopStockProduct;
import com.franquicias.domain.port.BranchRepository;
import com.franquicias.domain.port.FranchiseRepository;
import com.franquicias.domain.port.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class GetTopStockProductsUseCase {

    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;

    public Flux<TopStockProduct> execute(String franchiseId) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Franquicia no encontrada: " + franchiseId)))
                .flatMapMany(franchise -> branchRepository.findByFranchiseId(franchiseId))
                .concatMap(branch -> productRepository.findTopByBranchIdOrderByStockDescNameAsc(branch.id())
                        .map(product -> new TopStockProduct(product, branch)));
    }
}
