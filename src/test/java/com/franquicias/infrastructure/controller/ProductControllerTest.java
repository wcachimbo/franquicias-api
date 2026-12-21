package com.franquicias.infrastructure.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.franquicias.application.usecase.AddProductUseCase;
import com.franquicias.application.usecase.DeleteProductUseCase;
import com.franquicias.application.usecase.UpdateProductNameUseCase;
import com.franquicias.application.usecase.UpdateProductStockUseCase;
import com.franquicias.domain.exception.MessageCode;
import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@WebFluxTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private AddProductUseCase addProductUseCase;

    @MockBean
    private DeleteProductUseCase deleteProductUseCase;

    @MockBean
    private UpdateProductNameUseCase updateProductNameUseCase;

    @MockBean
    private UpdateProductStockUseCase updateProductStockUseCase;

    @Test
    void addProductReturns201WithIdNameStockAndBranchId() {
        when(addProductUseCase.execute("b1", "Laptop", 10))
                .thenReturn(Mono.just(new Product("p1", "Laptop", 10, "b1")));

        webTestClient.post()
                .uri("/api/v1/branches/b1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Laptop\",\"stock\":10}")
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isEqualTo("p1")
                .jsonPath("$.name").isEqualTo("Laptop")
                .jsonPath("$.stock").isEqualTo(10)
                .jsonPath("$.branchId").isEqualTo("b1");
    }

    @Test
    void addProductToUnknownBranchReturns404() {
        when(addProductUseCase.execute("b999", "Laptop", 10))
                .thenReturn(Mono.error(new ResourceNotFoundException(MessageCode.BRANCH_NOT_FOUND_BY_ID, "b999")));

        webTestClient.post()
                .uri("/api/v1/branches/b999/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Laptop\",\"stock\":10}")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found")
                .jsonPath("$.message").isEqualTo("Sucursal no encontrada: b999")
                .jsonPath("$.path").isEqualTo("/api/v1/branches/b999/products");
    }

    @Test
    void addProductWithNegativeStockReturns400() {
        webTestClient.post()
                .uri("/api/v1/branches/b1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Laptop\",\"stock\":-1}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);

        verifyNoInteractions(addProductUseCase);
    }

    @Test
    void addProductWithBlankNameReturns400() {
        webTestClient.post()
                .uri("/api/v1/branches/b1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"   \",\"stock\":1}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);

        verifyNoInteractions(addProductUseCase);
    }

    @Test
    void deleteProductReturns204() {
        when(deleteProductUseCase.execute("b1", "p1")).thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/api/v1/branches/b1/products/p1")
                .exchange()
                .expectStatus().isNoContent()
                .expectBody().isEmpty();
    }

    @Test
    void deleteUnknownProductReturns404() {
        when(deleteProductUseCase.execute("b1", "p999"))
                .thenReturn(Mono.error(new ResourceNotFoundException(MessageCode.PRODUCT_NOT_FOUND_BY_ID, "p999")));

        webTestClient.delete()
                .uri("/api/v1/branches/b1/products/p999")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.message").isEqualTo("Producto no encontrado: p999")
                .jsonPath("$.path").isEqualTo("/api/v1/branches/b1/products/p999");
    }

    @Test
    void deleteProductFromUnknownBranchReturns404() {
        when(deleteProductUseCase.execute("b999", "p1"))
                .thenReturn(Mono.error(new ResourceNotFoundException(MessageCode.BRANCH_NOT_FOUND_BY_ID, "b999")));

        webTestClient.delete()
                .uri("/api/v1/branches/b999/products/p1")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.message").isEqualTo("Sucursal no encontrada: b999");
    }

    @Test
    void deleteProductThatBelongsToAnotherBranchReturns404() {
        when(deleteProductUseCase.execute("b1", "p1"))
                .thenReturn(Mono.error(new ResourceNotFoundException(MessageCode.PRODUCT_NOT_FOUND_BY_ID, "p1")));

        webTestClient.delete()
                .uri("/api/v1/branches/b1/products/p1")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.message").isEqualTo("Producto no encontrado: p1");
    }

    @Test
    void updateProductNameReturns200PreservingStockAndBranch() {
        when(updateProductNameUseCase.execute("p1", "Laptop Pro"))
                .thenReturn(Mono.just(new Product("p1", "Laptop Pro", 10, "b1")));

        webTestClient.patch()
                .uri("/api/v1/products/p1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Laptop Pro\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("p1")
                .jsonPath("$.name").isEqualTo("Laptop Pro")
                .jsonPath("$.stock").isEqualTo(10)
                .jsonPath("$.branchId").isEqualTo("b1");
    }

    @Test
    void updateUnknownProductNameReturns404() {
        when(updateProductNameUseCase.execute("p999", "Laptop Pro"))
                .thenReturn(Mono.error(new ResourceNotFoundException(MessageCode.PRODUCT_NOT_FOUND_BY_ID, "p999")));

        webTestClient.patch()
                .uri("/api/v1/products/p999")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Laptop Pro\"}")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.message").isEqualTo("Producto no encontrado: p999")
                .jsonPath("$.path").isEqualTo("/api/v1/products/p999");
    }

    @Test
    void updateProductWithBlankNameReturns400() {
        webTestClient.patch()
                .uri("/api/v1/products/p1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"   \"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);

        verifyNoInteractions(updateProductNameUseCase);
    }

    @Test
    void updateProductStockReturns200PreservingNameAndBranch() {
        when(updateProductStockUseCase.execute("p1", 25))
                .thenReturn(Mono.just(new Product("p1", "Laptop", 25, "b1")));

        webTestClient.patch()
                .uri("/api/v1/products/p1/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"stock\":25}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("p1")
                .jsonPath("$.name").isEqualTo("Laptop")
                .jsonPath("$.stock").isEqualTo(25)
                .jsonPath("$.branchId").isEqualTo("b1");
    }

    @Test
    void updateProductStockWithNegativeValueReturns400() {
        webTestClient.patch()
                .uri("/api/v1/products/p1/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"stock\":-1}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);

        verifyNoInteractions(updateProductStockUseCase);
    }

    @Test
    void updateProductStockWithMissingValueReturns400() {
        webTestClient.patch()
                .uri("/api/v1/products/p1/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);

        verifyNoInteractions(updateProductStockUseCase);
    }

    @Test
    void updateStockOfUnknownProductReturns404() {
        when(updateProductStockUseCase.execute("p999", 25))
                .thenReturn(Mono.error(new ResourceNotFoundException(MessageCode.PRODUCT_NOT_FOUND_BY_ID, "p999")));

        webTestClient.patch()
                .uri("/api/v1/products/p999/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"stock\":25}")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.message").isEqualTo("Producto no encontrado: p999")
                .jsonPath("$.path").isEqualTo("/api/v1/products/p999/stock");
    }
}
