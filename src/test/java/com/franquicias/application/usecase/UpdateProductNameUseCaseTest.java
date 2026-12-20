package com.franquicias.application.usecase;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Product;
import com.franquicias.domain.port.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class UpdateProductNameUseCaseTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private UpdateProductNameUseCase useCase;

    @Test
    void updatesNamePreservingStockAndBranch() {
        when(repository.findById("p1")).thenReturn(Mono.just(new Product("p1", "Laptop", 10, "b1")));
        when(repository.save(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("p1", "Laptop Pro"))
                .expectNextMatches(product -> "p1".equals(product.id())
                        && "Laptop Pro".equals(product.name())
                        && product.stock() == 10
                        && "b1".equals(product.branchId()))
                .verifyComplete();

        verify(repository).save(argThat(product -> "p1".equals(product.id())
                && "Laptop Pro".equals(product.name())
                && product.stock() == 10
                && "b1".equals(product.branchId())));
    }

    @Test
    void failsWhenProductDoesNotExist() {
        when(repository.findById("p999")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("p999", "Laptop Pro"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verify(repository, never()).save(any(Product.class));
    }

    @Test
    void rejectsBlankNameWithoutSaving() {
        when(repository.findById("p1")).thenReturn(Mono.just(new Product("p1", "Laptop", 10, "b1")));

        StepVerifier.create(useCase.execute("p1", "   "))
                .expectError(IllegalArgumentException.class)
                .verify();

        verify(repository, never()).save(any(Product.class));
    }
}
