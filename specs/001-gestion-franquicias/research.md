# Research: Gestión de franquicias, sucursales y productos

**Feature**: [spec.md](./spec.md)

## 1. Repositorio reactivo con Spring Data Reactive MongoDB

- **Decision:** Usar interfaces `ReactiveMongoRepository` en `infrastructure` con métodos derivados: `findByFranchiseId(String)` devuelve `Flux<Branch>` y `findTopByBranchIdOrderByStockDescNameAsc(String)` devuelve `Mono<Product>` para el mayor stock de una sucursal.
- **Rationale:** Spring Data genera consultas no bloqueantes y mantiene la persistencia simple; incluir `NameAsc` en la firma resuelve el empate en la propia consulta.
- **Alternatives considered:** `@Query`/`Aggregation` reactiva con `sort + limit 1` (más flexible pero verbosa); traer todos los productos y reducir en memoria con `reduce` (más tráfico y lógica fuera de la consulta).

## 2. Desempate determinista por stock

- **Decision:** Definir un orden total estable: `stock DESC, name ASC`. Si se requiere cubrir nombres duplicados, añadir `id ASC` como último criterio técnico.
- **Rationale:** Es determinista y no introduce una regla de negocio nueva; solo fija un orden consistente de lectura, cumpliendo el requerimiento de "devolver uno de forma consistente".
- **Alternatives considered:** Reducir en memoria con un `Comparator` (consume más memoria); desempatar por fecha de creación (exigiría un campo adicional no deseado).

## 3. Manejo global de errores en WebFlux

- **Decision:** `@RestControllerAdvice` con manejadores que retornan `Mono<ResponseEntity<ErrorResponse>>`. Mapear recurso no encontrado a `404`, conflicto de negocio a `409`, validación/`IllegalArgumentException` a `400` y cualquier otro error a `500`, con cuerpo `{ timestamp, status, error, message, path }`.
- **Rationale:** Centraliza el contrato de error, preserva el modelo reactivo y evita exponer trazas o detalles internos.
- **Alternatives considered:** `AbstractErrorWebExceptionHandler`/`ErrorAttributes` (más bajo nivel y más configuración); `onErrorResume` en cada controller (duplica lógica y rompe la uniformidad).

## 4. springdoc-openapi para WebFlux

- **Decision:** Agregar `org.springdoc:springdoc-openapi-starter-webflux-ui` y configurar únicamente las rutas de documentación por propiedades (`springdoc.api-docs.path`, `springdoc.swagger-ui.path`), con un bean `OpenAPI` mínimo para título y versión.
- **Rationale:** El starter auto-configura Swagger UI y el esquema de los endpoints WebFlux sin código adicional, suficiente para documentar `/api/v1`.
- **Alternatives considered:** `GroupedOpenApi` para agrupar `/api/v1/**` (útil si la API crece, no imprescindible ahora); contrato OpenAPI manual en YAML (duplica esfuerzo y puede desincronizarse).

## 5. Estrategia de pruebas

- **Decision:** Pruebas unitarias de casos de uso con JUnit 5 + Mockito sobre los puertos y `StepVerifier` para `Mono`/`Flux` (éxito, error y vacío). Pruebas de controllers con `@WebFluxTest` + `WebTestClient`, mockeando los casos de uso.
- **Rationale:** Valida la lógica y la semántica reactiva sin levantar MongoDB ni el contexto completo; `WebTestClient` comprueba contrato HTTP, validación y errores de forma aislada.
- **Alternatives considered:** `@SpringBootTest` con Testcontainers (más lento y fuera del objetivo unitario); usar `block()` en las pruebas (pierde verificación de señales reactivas).

## 6. Dockerfile multi-stage y docker-compose

- **Decision:** `Dockerfile` con etapa `build` (Maven + JDK 21, `mvn package -DskipTests`) y etapa `runtime` (JRE 21 slim) que copia el JAR y define `ENTRYPOINT`. `docker-compose.yml` con servicios `app` y `mongo`, usando `SPRING_DATA_MONGODB_URI` (default `mongodb://mongo:27017/franquicias`) y `SERVER_PORT` (default `8080`).
- **Rationale:** Imagen runtime pequeña y reproducible; las variables de entorno cumplen la constitución y permiten levantar todo con `docker compose up`.
- **Alternatives considered:** Imagen única con JDK y Maven (más grande y menos segura); `mvn spring-boot:build-image` (válido pero menos explícito que el multi-stage solicitado).

## Resolución de clarificaciones

No hay marcadores `NEEDS CLARIFICATION` pendientes. El stack, la arquitectura, el modelo de datos, la consulta de mayor stock y la configuración fueron definidos por el usuario.
