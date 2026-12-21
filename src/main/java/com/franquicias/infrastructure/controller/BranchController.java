package com.franquicias.infrastructure.controller;

import com.franquicias.application.usecase.AddBranchUseCase;
import com.franquicias.application.usecase.UpdateBranchNameUseCase;
import com.franquicias.infrastructure.dto.request.NameRequest;
import com.franquicias.infrastructure.dto.response.BranchResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Sucursales", description = "Operaciones sobre sucursales")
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
    @Operation(
            summary = "Agregar una sucursal a una franquicia",
            description = "Crea una sucursal y la asocia a una franquicia existente.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(implementation = NameRequest.class),
                            examples = @ExampleObject(name = "Crear sucursal",
                                    value = "{\"name\":\"Sucursal Centro\"}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Sucursal creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Franquicia no encontrada", content = @Content)
    })
    public Mono<BranchResponse> addBranch(
            @PathVariable String franchiseId,
            @Valid @RequestBody Mono<NameRequest> request) {
        return request.flatMap(body -> addBranchUseCase.execute(franchiseId, body.name()))
                .map(BranchResponse::from);
    }

    @PatchMapping("/api/v1/branches/{branchId}")
    @Operation(
            summary = "Actualizar el nombre de una sucursal",
            description = "Cambia el nombre de una sucursal existente.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(implementation = NameRequest.class),
                            examples = @ExampleObject(name = "Renombrar sucursal",
                                    value = "{\"name\":\"Sucursal Norte\"}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sucursal actualizada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Sucursal no encontrada", content = @Content)
    })
    public Mono<BranchResponse> updateName(
            @PathVariable String branchId,
            @Valid @RequestBody Mono<NameRequest> request) {
        return request.flatMap(body -> updateBranchNameUseCase.execute(branchId, body.name()))
                .map(BranchResponse::from);
    }
}
