package com.franquicias.infrastructure.controller;

import com.franquicias.infrastructure.persistence.repository.BranchMongoRepository;
import com.franquicias.infrastructure.persistence.repository.FranchiseMongoRepository;
import com.franquicias.infrastructure.persistence.repository.ProductMongoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class OpenApiDocumentationTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private FranchiseMongoRepository franchiseMongoRepository;

    @MockBean
    private BranchMongoRepository branchMongoRepository;

    @MockBean
    private ProductMongoRepository productMongoRepository;

    @Test
    void apiDocsEndpointIsAvailable() {
        webTestClient.get()
                .uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk();
    }
}
