package com.franquicias.infrastructure.controller;

import com.franquicias.application.usecase.AddProductUseCase;
import com.franquicias.application.usecase.DeleteProductUseCase;
import com.franquicias.application.usecase.UpdateProductNameUseCase;
import com.franquicias.application.usecase.UpdateProductStockUseCase;
import com.franquicias.infrastructure.dto.request.NameRequest;
import com.franquicias.infrastructure.dto.request.ProductRequest;
import com.franquicias.infrastructure.dto.request.StockRequest;
import com.franquicias.infrastructure.dto.response.ProductResponse;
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
    public Mono<ProductResponse> addProduct(
            @PathVariable String branchId,
            @Valid @RequestBody Mono<ProductRequest> request) {
        return request.flatMap(body -> addProductUseCase.execute(branchId, body.name(), body.stock()))
                .map(ProductResponse::from);
    }

    @DeleteMapping("/api/v1/branches/{branchId}/products/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteProduct(
            @PathVariable String branchId,
            @PathVariable String productId) {
        return deleteProductUseCase.execute(branchId, productId);
    }

    @PatchMapping("/api/v1/products/{productId}")
    public Mono<ProductResponse> updateName(
            @PathVariable String productId,
            @Valid @RequestBody Mono<NameRequest> request) {
        return request.flatMap(body -> updateProductNameUseCase.execute(productId, body.name()))
                .map(ProductResponse::from);
    }

    @PatchMapping("/api/v1/products/{productId}/stock")
    public Mono<ProductResponse> updateStock(
            @PathVariable String productId,
            @Valid @RequestBody Mono<StockRequest> request) {
        return request.flatMap(body -> updateProductStockUseCase.execute(productId, body.stock()))
                .map(ProductResponse::from);
    }
}
