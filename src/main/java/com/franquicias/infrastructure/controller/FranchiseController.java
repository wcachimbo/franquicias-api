package com.franquicias.infrastructure.controller;

import com.franquicias.application.usecase.CreateFranchiseUseCase;
import com.franquicias.application.usecase.UpdateFranchiseNameUseCase;
import com.franquicias.infrastructure.dto.request.NameRequest;
import com.franquicias.infrastructure.dto.response.FranchiseResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/franchises")
public class FranchiseController {

    private final CreateFranchiseUseCase createFranchiseUseCase;
    private final UpdateFranchiseNameUseCase updateFranchiseNameUseCase;

    public FranchiseController(CreateFranchiseUseCase createFranchiseUseCase,
                               UpdateFranchiseNameUseCase updateFranchiseNameUseCase) {
        this.createFranchiseUseCase = createFranchiseUseCase;
        this.updateFranchiseNameUseCase = updateFranchiseNameUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranchiseResponse> create(@Valid @RequestBody Mono<NameRequest> request) {
        return request.flatMap(body -> createFranchiseUseCase.execute(body.name()))
                .map(FranchiseResponse::from);
    }

    @PatchMapping("/{franchiseId}")
    public Mono<FranchiseResponse> updateName(
            @PathVariable String franchiseId,
            @Valid @RequestBody Mono<NameRequest> request) {
        return request.flatMap(body -> updateFranchiseNameUseCase.execute(franchiseId, body.name()))
                .map(FranchiseResponse::from);
    }
}
