package com.franquicias.application.usecase;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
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
class AddProductUseCaseTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private AddProductUseCase useCase;

    @Test
    void addsProductToExistingBranch() {
        when(branchRepository.findById("b1")).thenReturn(Mono.just(new Branch("b1", "Centro", "f1")));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> {
                    Product input = invocation.getArgument(0);
                    return Mono.just(new Product("p1", input.name(), input.stock(), input.branchId()));
                });

        StepVerifier.create(useCase.execute("b1", "Laptop", 10))
                .expectNextMatches(product -> "p1".equals(product.id())
                        && "Laptop".equals(product.name())
                        && product.stock() == 10
                        && "b1".equals(product.branchId()))
                .verifyComplete();

        verify(productRepository).save(argThat(product -> product.id() == null
                && "Laptop".equals(product.name())
                && product.stock() == 10
                && "b1".equals(product.branchId())));
    }

    @Test
    void failsWhenBranchDoesNotExistAndDoesNotSaveProduct() {
        when(branchRepository.findById("b999")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("b999", "Laptop", 10))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verifyNoInteractions(productRepository);
    }

    @Test
    void rejectsBlankNameWithoutSaving() {
        when(branchRepository.findById("b1")).thenReturn(Mono.just(new Branch("b1", "Centro", "f1")));

        StepVerifier.create(useCase.execute("b1", "   ", 10))
                .expectError(IllegalArgumentException.class)
                .verify();

        verifyNoInteractions(productRepository);
    }

    @Test
    void rejectsNegativeStockWithoutSaving() {
        when(branchRepository.findById("b1")).thenReturn(Mono.just(new Branch("b1", "Centro", "f1")));

        StepVerifier.create(useCase.execute("b1", "Laptop", -1))
                .expectError(IllegalArgumentException.class)
                .verify();

        verifyNoInteractions(productRepository);
    }
}
