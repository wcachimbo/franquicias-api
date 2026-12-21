package com.franquicias.infrastructure.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.franquicias.application.usecase.CreateFranchiseUseCase;
import com.franquicias.application.usecase.GetTopStockProductsUseCase;
import com.franquicias.application.usecase.UpdateFranchiseNameUseCase;
import com.franquicias.domain.exception.MessageCode;
import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Franchise;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@WebFluxTest(FranchiseController.class)
class FranchiseControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private CreateFranchiseUseCase createFranchiseUseCase;

    @MockBean
    private UpdateFranchiseNameUseCase updateFranchiseNameUseCase;

    @MockBean
    private GetTopStockProductsUseCase getTopStockProductsUseCase;

    @Test
    void createFranchiseReturns201WithIdAndName() {
        when(createFranchiseUseCase.execute("Franquicia Norte"))
                .thenReturn(Mono.just(new Franchise("f1", "Franquicia Norte")));

        webTestClient.post()
                .uri("/api/v1/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Franquicia Norte\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isEqualTo("f1")
                .jsonPath("$.name").isEqualTo("Franquicia Norte");
    }

    @Test
    void createFranchiseWithBlankNameReturns400() {
        webTestClient.post()
                .uri("/api/v1/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"  \"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.error").isEqualTo("Bad Request")
                .jsonPath("$.path").isEqualTo("/api/v1/franchises");

        verifyNoInteractions(createFranchiseUseCase);
    }

    @Test
    void updateFranchiseNameReturns200WithNewName() {
        when(updateFranchiseNameUseCase.execute("f1", "Nuevo nombre"))
                .thenReturn(Mono.just(new Franchise("f1", "Nuevo nombre")));

        webTestClient.patch()
                .uri("/api/v1/franchises/f1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Nuevo nombre\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("f1")
                .jsonPath("$.name").isEqualTo("Nuevo nombre");
    }

    @Test
    void updateUnknownFranchiseReturns404() {
        when(updateFranchiseNameUseCase.execute("f999", "Nuevo nombre"))
                .thenReturn(Mono.error(new ResourceNotFoundException(MessageCode.FRANCHISE_NOT_FOUND)));

        webTestClient.patch()
                .uri("/api/v1/franchises/f999")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Nuevo nombre\"}")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found")
                .jsonPath("$.message").isEqualTo("Franquicia no encontrada")
                .jsonPath("$.path").isEqualTo("/api/v1/franchises/f999");
    }

    @Test
    void updateFranchiseWithBlankNameReturns400() {
        webTestClient.patch()
                .uri("/api/v1/franchises/f1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"   \"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);

        verifyNoInteractions(updateFranchiseNameUseCase);
    }
}
