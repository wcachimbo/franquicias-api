# Implementation Plan: Gestión de franquicias, sucursales y productos

**Branch**: `001-gestion-franquicias` | **Date**: 2026-12-20 | **Spec**: [spec.md](./spec.md)

**Note**: Plan generado por `/speckit.plan`; `tasks.md` se creará con `/speckit.tasks`. No se crea una rama nueva: se trabaja sobre la feature activa.

## Summary

API REST reactiva para registrar franquicias, sucursales y productos, modificar nombres y stock, y consultar el producto con más stock por sucursal de una franquicia.

La solución usa Java 21, Spring Boot 3.x y WebFlux con Maven, MongoDB reactivo mediante Spring Data, Bean Validation en los DTOs de entrada, springdoc-openapi para la documentación y errores globales en formato JSON uniforme. El código se organiza en tres capas hexagonales (`domain`, `application`, `infrastructure`), con un caso de uso por cada uno de los nueve CU de la especificación. La configuración sensible se lee de variables de entorno con valores por defecto para desarrollo local y el arranque se hace con `docker-compose` (app + MongoDB). Quedan fuera de alcance Terraform y despliegue en la nube.

## Technical Context

**Language/Version**: Java 21

**Primary Dependencies**: Spring Boot 3.x, Spring WebFlux, Spring Data Reactive MongoDB, Bean Validation (Jakarta Validation), springdoc-openapi (webflux), Maven

**Storage**: MongoDB con tres colecciones separadas: `franchises`, `branches` y `products`, referenciadas por identificador

**Testing**: JUnit 5, Mockito, StepVerifier (flujos reactivos) y WebTestClient (controllers); sin MongoDB externo en pruebas unitarias

**Target Platform**: Servidor JVM 21 ejecutable en contenedor Docker; entorno local y contenedor con `docker-compose`

**Project Type**: web-service (API REST reactiva bajo `/api/v1`)

**Performance Goals**: Sin operaciones bloqueantes de extremo a extremo; la consulta de mayor stock combina los resultados de forma reactiva. La especificación no define objetivos numéricos de latencia.

**Constraints**: Dominio sin dependencias de Spring; `Mono`/`Flux` en toda la cadena; errores JSON uniformes con `400`/`404`/`409`/`500`; credenciales solo por variables de entorno; simplicidad, sin capas ni abstracciones adicionales; sin Terraform ni nube.

**Scale/Scope**: 9 casos de uso, 3 entidades, 9 endpoints y 3 colecciones; alcance limitado a franquicias, sucursales y productos.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **I. Programación reactiva — PASS**: Se usan WebFlux, `Mono`/`Flux` y repositorios reactivos en controladores, casos de uso y persistencia; no se introducen llamadas bloqueantes.
- **II. Arquitectura hexagonal y código sencillo — PASS**: Tres capas (`domain` → `application` → `infrastructure`), dependencias hacia el interior, `domain` sin Spring y un caso de uso por CU sin capas adicionales.
- **III. Base de datos MongoDB — PASS**: Spring Data Reactive MongoDB con repositorios que devuelven `Mono`/`Flux`; sin acceso bloqueante.
- **IV. Pruebas unitarias — PASS**: JUnit 5, Mockito y StepVerifier para casos de uso (éxito, error y vacío); WebTestClient para la capa web; las unitarias no requieren MongoDB externo.
- **V. Validaciones y manejo de errores — PASS**: Bean Validation en DTOs de request; `@RestControllerAdvice` centralizado con cuerpo uniforme y códigos `400`/`404`/`409`/`500`, sin detalles internos ni trazas. El `409` queda mapeado en el manejador global sin añadir casos de uso nuevos.
- **VI. Configuración y seguridad — PASS**: URI de MongoDB y puerto desde variables de entorno con valores por defecto; sin secretos en el repositorio; `Dockerfile` multi-stage y `docker-compose.yml` con app y MongoDB.
- **Restricciones del proyecto — PASS**: Solo franquicias, sucursales y productos; comunicación REST con respuestas JSON; Java 21 y Spring Boot 3; sin funcionalidades fuera de la especificación; sin Terraform ni despliegue en la nube.

Resultado: todos los gates pasan antes de la fase 0. No se requiere justificación de complejidad.

**Re-evaluación post-diseño**: tras `research.md`, `data-model.md`, `contracts/api-v1.md` y `quickstart.md`, los gates se mantienen en PASS. Las decisiones adoptadas (repositorios derivados reactivos, desempate por `stock DESC, name ASC`, `@RestControllerAdvice`, springdoc, pruebas con StepVerifier/WebTestClient y Dockerfile multi-stage) no introducen dependencias de Spring en `domain`, código bloqueante, secretos en el repositorio ni funcionalidades fuera de la especificación.

## Project Structure

### Documentation (this feature)

```text
specs/001-gestion-franquicias/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
pom.xml
Dockerfile
docker-compose.yml
src/main/resources/application.properties
src/main/resources/application-dev.properties
src/main/resources/application-prod.properties
src/main/java/com/franquicias/
├── FranquiciasApplication.java
├── domain/
│   ├── model/
│   │   ├── Franchise.java
│   │   ├── Branch.java
│   │   └── Product.java
│   └── port/
│       ├── FranchiseRepository.java
│       ├── BranchRepository.java
│       └── ProductRepository.java
├── application/
│   └── usecase/
│       ├── CreateFranchiseUseCase.java
│       ├── AddBranchUseCase.java
│       ├── AddProductUseCase.java
│       ├── DeleteProductUseCase.java
│       ├── UpdateProductStockUseCase.java
│       ├── GetTopStockProductsUseCase.java
│       ├── UpdateFranchiseNameUseCase.java
│       ├── UpdateBranchNameUseCase.java
│       └── UpdateProductNameUseCase.java
└── infrastructure/
    ├── controller/
    │   ├── FranchiseController.java
    │   ├── BranchController.java
    │   └── ProductController.java
    ├── dto/
    │   ├── request/
    │   └── response/
    ├── persistence/
    │   ├── document/
    │   └── adapter/
    ├── exception/
    │   └── GlobalExceptionHandler.java
    └── config/
        └── OpenApiConfig.java
src/test/java/com/franquicias/
├── application/usecase/     # JUnit 5 + Mockito + StepVerifier
└── infrastructure/controller/ # WebTestClient
```

**Structure Decision**: Proyecto Maven único, sin módulos hijos. Se mantienen exactamente tres capas; los modelos y puertos reactivos viven en `domain`, los nueve casos de uso en `application` y todo lo relacionado con HTTP, MongoDB, validación, errores y configuración en `infrastructure`. Los DTOs de request/response separan el contrato externo de los modelos de dominio. No se añaden capas, módulos ni patrones que la especificación no necesita.

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

Sin violaciones de la constitución: no se requiere justificación de complejidad adicional.
