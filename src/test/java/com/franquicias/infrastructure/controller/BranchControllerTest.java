package com.franquicias.infrastructure.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.franquicias.application.usecase.AddBranchUseCase;
import com.franquicias.application.usecase.UpdateBranchNameUseCase;
import com.franquicias.domain.exception.MessageCode;
import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Branch;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@WebFluxTest(BranchController.class)
class BranchControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private AddBranchUseCase addBranchUseCase;

    @MockBean
    private UpdateBranchNameUseCase updateBranchNameUseCase;

    @Test
    void addBranchReturns201WithIdNameAndFranchiseId() {
        when(addBranchUseCase.execute("f1", "Centro"))
                .thenReturn(Mono.just(new Branch("b1", "Centro", "f1")));

        webTestClient.post()
                .uri("/api/v1/franchises/f1/branches")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Centro\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isEqualTo("b1")
                .jsonPath("$.name").isEqualTo("Centro")
                .jsonPath("$.franchiseId").isEqualTo("f1");
    }

    @Test
    void addBranchToUnknownFranchiseReturns404() {
        when(addBranchUseCase.execute("f999", "Centro"))
                .thenReturn(Mono.error(new ResourceNotFoundException(MessageCode.FRANCHISE_NOT_FOUND_BY_ID, "f999")));

        webTestClient.post()
                .uri("/api/v1/franchises/f999/branches")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Centro\"}")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found")
                .jsonPath("$.message").isEqualTo("Franquicia no encontrada: f999")
                .jsonPath("$.path").isEqualTo("/api/v1/franchises/f999/branches");
    }

    @Test
    void addBranchWithBlankNameReturns400() {
        webTestClient.post()
                .uri("/api/v1/franchises/f1/branches")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"   \"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);

        verifyNoInteractions(addBranchUseCase);
    }

    @Test
    void updateBranchNameReturns200PreservingFranchiseId() {
        when(updateBranchNameUseCase.execute("b1", "Nuevo nombre"))
                .thenReturn(Mono.just(new Branch("b1", "Nuevo nombre", "f1")));

        webTestClient.patch()
                .uri("/api/v1/branches/b1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Nuevo nombre\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("b1")
                .jsonPath("$.name").isEqualTo("Nuevo nombre")
                .jsonPath("$.franchiseId").isEqualTo("f1");
    }

    @Test
    void updateUnknownBranchReturns404() {
        when(updateBranchNameUseCase.execute("b999", "Nuevo nombre"))
                .thenReturn(Mono.error(new ResourceNotFoundException(MessageCode.BRANCH_NOT_FOUND_BY_ID, "b999")));

        webTestClient.patch()
                .uri("/api/v1/branches/b999")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Nuevo nombre\"}")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.message").isEqualTo("Sucursal no encontrada: b999")
                .jsonPath("$.path").isEqualTo("/api/v1/branches/b999");
    }

    @Test
    void updateBranchWithBlankNameReturns400() {
        webTestClient.patch()
                .uri("/api/v1/branches/b1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"   \"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);

        verifyNoInteractions(updateBranchNameUseCase);
    }
}
