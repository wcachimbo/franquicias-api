package com.franquicias.infrastructure.controller;

import com.franquicias.application.usecase.AddBranchUseCase;
import com.franquicias.application.usecase.UpdateBranchNameUseCase;
import com.franquicias.infrastructure.dto.request.NameRequest;
import com.franquicias.infrastructure.dto.response.BranchResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class BranchController {

    private final AddBranchUseCase addBranchUseCase;
    private final UpdateBranchNameUseCase updateBranchNameUseCase;

    public BranchController(AddBranchUseCase addBranchUseCase,
                            UpdateBranchNameUseCase updateBranchNameUseCase) {
        this.addBranchUseCase = addBranchUseCase;
        this.updateBranchNameUseCase = updateBranchNameUseCase;
    }

    @PostMapping("/api/v1/franchises/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<BranchResponse> addBranch(
            @PathVariable String franchiseId,
            @Valid @RequestBody Mono<NameRequest> request) {
        return request.flatMap(body -> addBranchUseCase.execute(franchiseId, body.name()))
                .map(BranchResponse::from);
    }

    @PatchMapping("/api/v1/branches/{branchId}")
    public Mono<BranchResponse> updateName(
            @PathVariable String branchId,
            @Valid @RequestBody Mono<NameRequest> request) {
        return request.flatMap(body -> updateBranchNameUseCase.execute(branchId, body.name()))
                .map(BranchResponse::from);
    }
}
