package com.franquicias.domain.port;

import com.franquicias.domain.model.Branch;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BranchRepository {
    /**
     * Guarda una sucursal en el repositorio.
     *
     * @param branch La sucursal a guardar.
     * @return Un Mono que emite la sucursal guardada.
     */
    Mono<Branch> save(Branch branch);

    /**
     * Busca una sucursal por su ID en el repositorio.
     *
     * @param id El ID de la sucursal a buscar.
     * @return Un Mono que emite la sucursal encontrada o vacío si no existe.
     */
    Mono<Branch> findById(String id);

    /**
     * Busca todas las sucursales asociadas a una franquicia específica.
     *
     * @param franchiseId El ID de la franquicia.
     * @return Un Flux que emite las sucursales encontradas.
     */
    Flux<Branch> findByFranchiseId(String franchiseId);
}
