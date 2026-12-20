package com.franquicias.application.usecase;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Branch;
import com.franquicias.domain.model.Product;
import com.franquicias.domain.port.BranchRepository;
import com.franquicias.domain.port.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class DeleteProductUseCaseTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private DeleteProductUseCase useCase;

    @Test
    void deletesProductWhenItBelongsToBranch() {
        when(branchRepository.findById("b1")).thenReturn(Mono.just(new Branch("b1", "Centro", "f1")));
        when(productRepository.findById("p1")).thenReturn(Mono.just(new Product("p1", "Laptop", 10, "b1")));
        when(productRepository.deleteById("p1")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("b1", "p1"))
                .verifyComplete();

        verify(productRepository).deleteById("p1");
    }

    @Test
    void failsWhenBranchDoesNotExistAndDoesNotDelete() {
        when(branchRepository.findById("b999")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("b999", "p1"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verifyNoInteractions(productRepository);
    }

    @Test
    void failsWhenProductDoesNotExist() {
        when(branchRepository.findById("b1")).thenReturn(Mono.just(new Branch("b1", "Centro", "f1")));
        when(productRepository.findById("p999")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("b1", "p999"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verify(productRepository, never()).deleteById(any());
    }

    @Test
    void failsWhenProductBelongsToAnotherBranch() {
        when(branchRepository.findById("b1")).thenReturn(Mono.just(new Branch("b1", "Centro", "f1")));
        when(productRepository.findById("p1")).thenReturn(Mono.just(new Product("p1", "Laptop", 10, "b2")));

        StepVerifier.create(useCase.execute("b1", "p1"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verify(productRepository, never()).deleteById(any());
    }
}
