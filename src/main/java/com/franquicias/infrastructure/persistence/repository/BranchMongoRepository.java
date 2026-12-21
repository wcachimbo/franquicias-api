package com.franquicias.infrastructure.persistence.repository;

import com.franquicias.infrastructure.persistence.document.BranchDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface BranchMongoRepository extends ReactiveMongoRepository<BranchDocument, String> {
    /**
     * Busca todas las sucursales asociadas a una franquicia específica.
     *
     * @param franchiseId El ID de la franquicia.
     * @return Un flujo de documentos de sucursal asociados a la franquicia.
     */
    Flux<BranchDocument> findByFranchiseId(String franchiseId);
}
