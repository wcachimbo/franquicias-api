package com.franquicias.domain.port;

import com.franquicias.domain.model.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductRepository {

    /**
     * Guarda un producto en el repositorio.
     * @param product El producto a guardar.
     * @return Mono<Product> que emite el producto guardado.
     */
    Mono<Product> save(Product product);

    /**
     * Busca un producto por su ID en el repositorio.
     * @param id El ID del producto a buscar.
     * @return Mono<Product> que emite el producto encontrado o vacío si no existe.
     */
    Mono<Product> findById(String id);

    /**
     * Elimina un producto por su ID del repositorio.
     * @param id El ID del producto a eliminar.
     * @return Mono<Void> que emite cuando se completa la eliminación.
     */
    Mono<Void> deleteById(String id);

    /**
     * Busca todos los productos asociados a una sucursal específica.
     * @param branchId El ID de la sucursal.
     * @return Flux<Product> que emite los productos encontrados.
     */
    Flux<Product> findByBranchId(String branchId);

    /**
     * Busca el producto con mayor stock en una sucursal específica.
     * @param branchId El ID de la sucursal.
     * @return Mono<Product> que emite el producto con mayor stock o vacío si no existe.
     */
    Mono<Product> findTopByBranchIdOrderByStockDescNameAsc(String branchId);
}
