package com.franquicias.infrastructure.controller;

import com.franquicias.application.usecase.AddProductUseCase;
import com.franquicias.application.usecase.DeleteProductUseCase;
import com.franquicias.application.usecase.UpdateProductNameUseCase;
import com.franquicias.application.usecase.UpdateProductStockUseCase;
import com.franquicias.infrastructure.dto.request.NameRequest;
import com.franquicias.infrastructure.dto.request.ProductRequest;
import com.franquicias.infrastructure.dto.request.StockRequest;
import com.franquicias.infrastructure.dto.response.ProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@Tag(name = "Productos", description = "Operaciones sobre productos")
public class ProductController {

    private final AddProductUseCase addProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final UpdateProductNameUseCase updateProductNameUseCase;
    private final UpdateProductStockUseCase updateProductStockUseCase;

    public ProductController(AddProductUseCase addProductUseCase,
                            DeleteProductUseCase deleteProductUseCase,
                            UpdateProductNameUseCase updateProductNameUseCase,
                            UpdateProductStockUseCase updateProductStockUseCase) {
        this.addProductUseCase = addProductUseCase;
        this.deleteProductUseCase = deleteProductUseCase;
        this.updateProductNameUseCase = updateProductNameUseCase;
        this.updateProductStockUseCase = updateProductStockUseCase;
    }

    @PostMapping("/api/v1/branches/{branchId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Agregar un producto a una sucursal",
            description = "Crea un producto con nombre y stock inicial en una sucursal existente.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(implementation = ProductRequest.class),
                            examples = @ExampleObject(name = "Crear producto",
                                    value = "{\"name\":\"Laptop\",\"stock\":10}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Sucursal no encontrada", content = @Content)
    })
    public Mono<ProductResponse> addProduct(
            @PathVariable String branchId,
            @Valid @RequestBody Mono<ProductRequest> request) {
        return request.flatMap(body -> addProductUseCase.execute(branchId, body.name(), body.stock()))
                .map(ProductResponse::from);
    }

    @DeleteMapping("/api/v1/branches/{branchId}/products/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Eliminar un producto de una sucursal",
            description = "Elimina un producto que pertenece a la sucursal indicada. Si no existe o pertenece a otra sucursal, responde 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado"),
            @ApiResponse(responseCode = "404", description = "Sucursal o producto no encontrado", content = @Content)
    })
    public Mono<Void> deleteProduct(
            @PathVariable String branchId,
            @PathVariable String productId) {
        return deleteProductUseCase.execute(branchId, productId);
    }

    @PatchMapping("/api/v1/products/{productId}")
    @Operation(
            summary = "Actualizar el nombre de un producto",
            description = "Cambia el nombre de un producto existente conservando su stock y sucursal.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(implementation = NameRequest.class),
                            examples = @ExampleObject(name = "Renombrar producto",
                                    value = "{\"name\":\"Laptop Pro\"}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    })
    public Mono<ProductResponse> updateName(
            @PathVariable String productId,
            @Valid @RequestBody Mono<NameRequest> request) {
        return request.flatMap(body -> updateProductNameUseCase.execute(productId, body.name()))
                .map(ProductResponse::from);
    }

    @PatchMapping("/api/v1/products/{productId}/stock")
    @Operation(
            summary = "Modificar el stock de un producto",
            description = "Reemplaza el stock actual por un valor absoluto entero mayor o igual a 0.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(implementation = StockRequest.class),
                            examples = @ExampleObject(name = "Actualizar stock",
                                    value = "{\"stock\":25}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    })
    public Mono<ProductResponse> updateStock(
            @PathVariable String productId,
            @Valid @RequestBody Mono<StockRequest> request) {
        return request.flatMap(body -> updateProductStockUseCase.execute(productId, body.stock()))
                .map(ProductResponse::from);
    }
}
