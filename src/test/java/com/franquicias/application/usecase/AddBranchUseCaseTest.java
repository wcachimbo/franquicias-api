package com.franquicias.application.usecase;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.franquicias.domain.exception.ResourceNotFoundException;
import com.franquicias.domain.model.Branch;
import com.franquicias.domain.model.Franchise;
import com.franquicias.domain.port.BranchRepository;
import com.franquicias.domain.port.FranchiseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class AddBranchUseCaseTest {

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private AddBranchUseCase useCase;

    @Test
    void addsBranchToExistingFranchise() {
        when(franchiseRepository.findById("f1"))
                .thenReturn(Mono.just(new Franchise("f1", "Franquicia Norte")));
        when(branchRepository.save(any(Branch.class)))
                .thenAnswer(invocation -> {
                    Branch input = invocation.getArgument(0);
                    return Mono.just(new Branch("b1", input.name(), input.franchiseId()));
                });

        StepVerifier.create(useCase.execute("f1", "Centro"))
                .expectNextMatches(branch -> "b1".equals(branch.id())
                        && "Centro".equals(branch.name())
                        && "f1".equals(branch.franchiseId()))
                .verifyComplete();

        verify(branchRepository).save(argThat(branch -> branch.id() == null
                && "Centro".equals(branch.name())
                && "f1".equals(branch.franchiseId())));
    }

    @Test
    void failsWhenFranchiseDoesNotExistAndDoesNotSaveBranch() {
        when(franchiseRepository.findById("f999")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("f999", "Centro"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verifyNoInteractions(branchRepository);
    }

    @Test
    void rejectsBlankNameWithoutSaving() {
        when(franchiseRepository.findById("f1"))
                .thenReturn(Mono.just(new Franchise("f1", "Franquicia Norte")));

        StepVerifier.create(useCase.execute("f1", "   "))
                .expectError(IllegalArgumentException.class)
                .verify();

        verifyNoInteractions(branchRepository);
    }
}
