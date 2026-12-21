package com.franquicias.domain.port;

import com.franquicias.domain.model.Franchise;
import reactor.core.publisher.Mono;

public interface FranchiseRepository {
    /**
     * Guarda una franquicia en el repositorio.
     * @param franchise La franquicia a guardar.
     * @return Mono<Franchise> que emite la franquicia guardada.
     */
    Mono<Franchise> save(Franchise franchise);

    /**
     * Busca una franquicia por su ID en el repositorio.
     * @param id El ID de la franquicia a buscar.
     * @return Mono<Franchise> que emite la franquicia encontrada o vacío si no existe.
     */
    Mono<Franchise> findById(String id);
}
