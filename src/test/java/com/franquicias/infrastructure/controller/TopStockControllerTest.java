package com.franquicias.infrastructure.controller;

import static org.mockito.Mockito.when;

import com.franquicias.application.usecase.CreateFranchiseUseCase;
import com.franquicias.application.usecase.GetTopStockProductsUseCase;
import com.franquicias.application.usecase.UpdateFranchiseNameUseCase;
import com.franquicias.domain.exception.MessageCode;
import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Branch;
import com.franquicias.domain.model.Product;
import com.franquicias.domain.model.TopStockProduct;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;

@WebFluxTest(FranchiseController.class)
class TopStockControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private CreateFranchiseUseCase createFranchiseUseCase;

    @MockBean
    private UpdateFranchiseNameUseCase updateFranchiseNameUseCase;

    @MockBean
    private GetTopStockProductsUseCase getTopStockProductsUseCase;

    @Test
    void returnsTopStockProductsPerBranch() {
        when(getTopStockProductsUseCase.execute("f1")).thenReturn(Flux.just(
                new TopStockProduct(new Product("p2", "Mouse", 25, "b1"), new Branch("b1", "Centro", "f1")),
                new TopStockProduct(new Product("p3", "Laptop", 30, "b2"), new Branch("b2", "Norte", "f1"))));

        webTestClient.get()
                .uri("/api/v1/franchises/f1/top-stock-products")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[0].product.id").isEqualTo("p2")
                .jsonPath("$[0].product.name").isEqualTo("Mouse")
                .jsonPath("$[0].product.stock").isEqualTo(25)
                .jsonPath("$[0].product.branchId").isEqualTo("b1")
                .jsonPath("$[0].branch.id").isEqualTo("b1")
                .jsonPath("$[0].branch.name").isEqualTo("Centro")
                .jsonPath("$[0].branch.franchiseId").isEqualTo("f1")
                .jsonPath("$[1].product.id").isEqualTo("p3")
                .jsonPath("$[1].branch.id").isEqualTo("b2")
                .jsonPath("$[1].branch.name").isEqualTo("Norte");
    }

    @Test
    void returnsEmptyListWhenFranchiseHasNoBranchesWithProducts() {
        when(getTopStockProductsUseCase.execute("f1")).thenReturn(Flux.empty());

        webTestClient.get()
                .uri("/api/v1/franchises/f1/top-stock-products")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(0);
    }

    @Test
    void returns404WhenFranchiseDoesNotExist() {
        when(getTopStockProductsUseCase.execute("f999"))
                .thenReturn(Flux.error(new ResourceNotFoundException(MessageCode.FRANCHISE_NOT_FOUND_BY_ID, "f999")));

        webTestClient.get()
                .uri("/api/v1/franchises/f999/top-stock-products")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.message").isEqualTo("Franquicia no encontrada: f999")
                .jsonPath("$.path").isEqualTo("/api/v1/franchises/f999/top-stock-products");
    }
}
