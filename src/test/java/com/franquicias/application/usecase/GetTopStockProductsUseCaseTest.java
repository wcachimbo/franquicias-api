package com.franquicias.application.usecase;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Branch;
import com.franquicias.domain.model.Franchise;
import com.franquicias.domain.model.Product;
import com.franquicias.domain.port.BranchRepository;
import com.franquicias.domain.port.FranchiseRepository;
import com.franquicias.domain.port.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class GetTopStockProductsUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private GetTopStockProductsUseCase useCase;

    @Test
    void returnsTopStockProductPerBranchPreservingBranchOrder() {
        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(new Franchise("f1", "Franquicia Norte")));
        when(branchRepository.findByFranchiseId("f1")).thenReturn(Flux.just(
                new Branch("b1", "Centro", "f1"),
                new Branch("b2", "Norte", "f1")));
        when(productRepository.findTopByBranchIdOrderByStockDescNameAsc("b1"))
                .thenReturn(Mono.just(new Product("p1", "Mouse", 25, "b1")));
        when(productRepository.findTopByBranchIdOrderByStockDescNameAsc("b2"))
                .thenReturn(Mono.just(new Product("p3", "Laptop", 30, "b2")));

        StepVerifier.create(useCase.execute("f1"))
                .expectNextMatches(result -> "b1".equals(result.branch().id())
                        && "p1".equals(result.product().id())
                        && result.product().stock() == 25)
                .expectNextMatches(result -> "b2".equals(result.branch().id())
                        && "p3".equals(result.product().id())
                        && result.product().stock() == 30)
                .verifyComplete();
    }

    @Test
    void resolvesTieByNameAscAsProvidedByRepository() {
        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(new Franchise("f1", "Franquicia Norte")));
        when(branchRepository.findByFranchiseId("f1")).thenReturn(Flux.just(new Branch("b1", "Centro", "f1")));
        when(productRepository.findTopByBranchIdOrderByStockDescNameAsc("b1"))
                .thenReturn(Mono.just(new Product("p2", "Alfombra", 10, "b1")));

        StepVerifier.create(useCase.execute("f1"))
                .expectNextMatches(result -> "Alfombra".equals(result.product().name())
                        && result.product().stock() == 10
                        && "b1".equals(result.branch().id()))
                .verifyComplete();
    }

    @Test
    void omitsBranchesWithoutProducts() {
        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(new Franchise("f1", "Franquicia Norte")));
        when(branchRepository.findByFranchiseId("f1")).thenReturn(Flux.just(
                new Branch("b1", "Centro", "f1"),
                new Branch("b2", "Vacia", "f1"),
                new Branch("b3", "Norte", "f1")));
        when(productRepository.findTopByBranchIdOrderByStockDescNameAsc("b1"))
                .thenReturn(Mono.just(new Product("p1", "Mouse", 25, "b1")));
        when(productRepository.findTopByBranchIdOrderByStockDescNameAsc("b2"))
                .thenReturn(Mono.empty());
        when(productRepository.findTopByBranchIdOrderByStockDescNameAsc("b3"))
                .thenReturn(Mono.just(new Product("p3", "Laptop", 30, "b3")));

        StepVerifier.create(useCase.execute("f1"))
                .expectNextMatches(result -> "b1".equals(result.branch().id()))
                .expectNextMatches(result -> "b3".equals(result.branch().id()))
                .verifyComplete();
    }

    @Test
    void returnsEmptyWhenFranchiseHasNoBranches() {
        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(new Franchise("f1", "Franquicia Norte")));
        when(branchRepository.findByFranchiseId("f1")).thenReturn(Flux.empty());

        StepVerifier.create(useCase.execute("f1"))
                .verifyComplete();

        verifyNoInteractions(productRepository);
    }

    @Test
    void failsWhenFranchiseDoesNotExist() {
        when(franchiseRepository.findById("f999")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("f999"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verifyNoInteractions(branchRepository, productRepository);
    }
}
