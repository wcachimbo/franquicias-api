package com.franquicias.infrastructure.controller;

import com.franquicias.application.usecase.CreateFranchiseUseCase;
import com.franquicias.application.usecase.GetTopStockProductsUseCase;
import com.franquicias.application.usecase.UpdateFranchiseNameUseCase;
import com.franquicias.infrastructure.dto.request.NameRequest;
import com.franquicias.infrastructure.dto.response.FranchiseResponse;
import com.franquicias.infrastructure.dto.response.TopStockProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/franchises")
@Tag(name = "Franquicias", description = "Operaciones sobre franquicias")
public class FranchiseController {

    private final CreateFranchiseUseCase createFranchiseUseCase;
    private final UpdateFranchiseNameUseCase updateFranchiseNameUseCase;
    private final GetTopStockProductsUseCase getTopStockProductsUseCase;

    public FranchiseController(CreateFranchiseUseCase createFranchiseUseCase,
                               UpdateFranchiseNameUseCase updateFranchiseNameUseCase,
                               GetTopStockProductsUseCase getTopStockProductsUseCase) {
        this.createFranchiseUseCase = createFranchiseUseCase;
        this.updateFranchiseNameUseCase = updateFranchiseNameUseCase;
        this.getTopStockProductsUseCase = getTopStockProductsUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear una franquicia",
            description = "Registra una nueva franquicia con su nombre.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(implementation = NameRequest.class),
                            examples = @ExampleObject(name = "Crear franquicia",
                                    value = "{\"name\":\"Franquicia Norte\"}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Franquicia creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    })
    public Mono<FranchiseResponse> create(@Valid @RequestBody Mono<NameRequest> request) {
        return request.flatMap(body -> createFranchiseUseCase.execute(body.name()))
                .map(FranchiseResponse::from);
    }

    @PatchMapping("/{franchiseId}")
    @Operation(
            summary = "Actualizar el nombre de una franquicia",
            description = "Cambia el nombre de una franquicia existente.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(implementation = NameRequest.class),
                            examples = @ExampleObject(name = "Renombrar franquicia",
                                    value = "{\"name\":\"Franquicia Centro\"}"))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Franquicia actualizada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Franquicia no encontrada", content = @Content)
    })
    public Mono<FranchiseResponse> updateName(
            @PathVariable String franchiseId,
            @Valid @RequestBody Mono<NameRequest> request) {
        return request.flatMap(body -> updateFranchiseNameUseCase.execute(franchiseId, body.name()))
                .map(FranchiseResponse::from);
    }

    @GetMapping("/{franchiseId}/top-stock-products")
    @Operation(
            summary = "Consultar el producto con más stock por sucursal",
            description = "Devuelve, por cada sucursal de la franquicia, el producto con mayor stock. Las sucursales sin productos no aparecen. Si hay empate de stock, se desempata por nombre ascendente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta exitosa"),
            @ApiResponse(responseCode = "404", description = "Franquicia no encontrada", content = @Content)
    })
    public Flux<TopStockProductResponse> topStockProducts(@PathVariable String franchiseId) {
        return getTopStockProductsUseCase.execute(franchiseId)
                .map(result -> TopStockProductResponse.of(result.product(), result.branch()));
    }
}
