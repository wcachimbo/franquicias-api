package com.franquicias.infrastructure.persistence.repository;

import com.franquicias.infrastructure.persistence.document.ProductDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductMongoRepository extends ReactiveMongoRepository<ProductDocument, String> {
    /**
     * Busca todos los productos asociados a una sucursal específica.
     *
     * @param branchId El ID de la sucursal.
     * @return Un flujo de documentos de producto asociados a la sucursal.
     */
    Flux<ProductDocument> findByBranchId(String branchId);

    /**
     * Busca el producto con más stock asociado a una sucursal específica, ordenado por nombre ascendente.
     *
     * @param branchId El ID de la sucursal.
     * @return Un Mono que emite el producto encontrado o vacío si no existe.
     */
    Mono<ProductDocument> findTopByBranchIdOrderByStockDescNameAsc(String branchId);
}
