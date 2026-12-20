package com.franquicias.application.usecase;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.franquicias.domain.exception.ResourceNotFoundException;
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
class UpdateFranchiseNameUseCaseTest {

    @Mock
    private FranchiseRepository repository;

    @InjectMocks
    private UpdateFranchiseNameUseCase useCase;

    @Test
    void updatesNamePreservingId() {
        when(repository.findById("f1")).thenReturn(Mono.just(new Franchise("f1", "Nombre anterior")));
        when(repository.save(any(Franchise.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("f1", "Nombre nuevo"))
                .expectNextMatches(franchise -> "f1".equals(franchise.id())
                        && "Nombre nuevo".equals(franchise.name()))
                .verifyComplete();

        verify(repository).save(argThat(franchise -> "f1".equals(franchise.id())
                && "Nombre nuevo".equals(franchise.name())));
    }

    @Test
    void failsWhenFranchiseDoesNotExist() {
        when(repository.findById("f999")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("f999", "Nombre nuevo"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verify(repository, never()).save(any(Franchise.class));
    }

    @Test
    void rejectsBlankNameWithoutSaving() {
        when(repository.findById("f1")).thenReturn(Mono.just(new Franchise("f1", "Nombre anterior")));

        StepVerifier.create(useCase.execute("f1", "   "))
                .expectError(IllegalArgumentException.class)
                .verify();

        verify(repository, never()).save(any(Franchise.class));
    }
}
