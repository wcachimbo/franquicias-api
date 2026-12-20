package com.franquicias.application.usecase;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.franquicias.domain.model.Franchise;
import com.franquicias.domain.port.FranchiseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class CreateFranchiseUseCaseTest {

    @Mock
    private FranchiseRepository repository;

    @InjectMocks
    private CreateFranchiseUseCase useCase;

    @Test
    void createsFranchiseWithRepositoryGeneratedId() {
        when(repository.save(any(Franchise.class)))
                .thenAnswer(invocation -> {
                    Franchise input = invocation.getArgument(0);
                    return Mono.just(new Franchise("f1", input.name()));
                });

        StepVerifier.create(useCase.execute("Franquicia Norte"))
                .expectNextMatches(franchise -> "f1".equals(franchise.id())
                        && "Franquicia Norte".equals(franchise.name()))
                .verifyComplete();

        verify(repository).save(org.mockito.ArgumentMatchers.argThat(
                franchise -> franchise.id() == null && "Franquicia Norte".equals(franchise.name())));
    }

    @Test
    void rejectsBlankNameWithoutSaving() {
        StepVerifier.create(useCase.execute("   "))
                .expectError(IllegalArgumentException.class)
                .verify();

        verify(repository, never()).save(any(Franchise.class));
    }

    @Test
    void propagatesRepositoryError() {
        when(repository.save(any(Franchise.class)))
                .thenReturn(Mono.error(new IllegalStateException("MongoDB no disponible")));

        StepVerifier.create(useCase.execute("Franquicia Norte"))
                .expectErrorMatches(error -> error instanceof IllegalStateException
                        && "MongoDB no disponible".equals(error.getMessage()))
                .verify();
    }
}
