package com.franquicias.application.usecase;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Branch;
import com.franquicias.domain.port.BranchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class UpdateBranchNameUseCaseTest {

    @Mock
    private BranchRepository repository;

    @InjectMocks
    private UpdateBranchNameUseCase useCase;

    @Test
    void updatesNamePreservingFranchiseRelationship() {
        when(repository.findById("b1")).thenReturn(Mono.just(new Branch("b1", "Centro", "f1")));
        when(repository.save(any(Branch.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("b1", "Nuevo nombre"))
                .expectNextMatches(branch -> "b1".equals(branch.id())
                        && "Nuevo nombre".equals(branch.name())
                        && "f1".equals(branch.franchiseId()))
                .verifyComplete();

        verify(repository).save(argThat(branch -> "b1".equals(branch.id())
                && "Nuevo nombre".equals(branch.name())
                && "f1".equals(branch.franchiseId())));
    }

    @Test
    void failsWhenBranchDoesNotExist() {
        when(repository.findById("b999")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("b999", "Nuevo nombre"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verify(repository, never()).save(any(Branch.class));
    }

    @Test
    void rejectsBlankNameWithoutSaving() {
        when(repository.findById("b1")).thenReturn(Mono.just(new Branch("b1", "Centro", "f1")));

        StepVerifier.create(useCase.execute("b1", "   "))
                .expectError(IllegalArgumentException.class)
                .verify();

        verify(repository, never()).save(any(Branch.class));
    }
}
