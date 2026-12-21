# Franquicias API

API REST reactiva para administrar franquicias, sus sucursales y los productos ofertados en cada sucursal, incluyendo el control de stock y la consulta del producto con mayor stock por sucursal.

> Proyecto desarrollado con enfoque de desarrollo guiado por especificaciones (Spec Kit) y asistencia de IA.

## Descripción del proyecto

El sistema permite:

- Crear franquicias y actualizar su nombre.
- Agregar sucursales a una franquicia y actualizar su nombre.
- Agregar productos a una sucursal, actualizar su nombre, modificar su stock y eliminarlos.
- Consultar, para una franquicia, el producto con más stock de cada sucursal que tenga productos.

La API se expone bajo `/api/v1`, responde en JSON y no requiere autenticación en esta versión.

## Tecnologías

- Java 21
- Spring Boot 3 (WebFlux)
- Spring Data Reactive MongoDB
- Maven
- MongoDB 7
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, Reactor Test, WebTestClient
- Docker y Docker Compose

## Arquitectura

### Capas hexagonales

El código se organiza en tres capas con dependencias hacia el interior (`infrastructure -> application -> domain`):

```text
src/main/java/com/franquicias/
├── domain/          # Modelos y puertos (sin dependencias de Spring)
│   ├── model/       # Franchise, Branch, Product, TopStockProduct
│   ├── port/        # FranchiseRepository, BranchRepository, ProductRepository
│   └── exception/   # Excepciones de dominio
├── application/     # Casos de uso (un caso de uso por operación)
│   └── usecase/
└── infrastructure/  # Adaptadores de entrada/salida
    ├── controller/  # Controladores REST (WebFlux)
    ├── dto/         # Request/Response DTOs
    ├── persistence/ # Documentos Mongo y adapters de repositorio
    ├── exception/   # ErrorResponse + GlobalExceptionHandler
    └── config/      # Configuración OpenAPI
```

Reglas clave: el dominio no depende de frameworks; los casos de uso exponen `Mono`/`Flux`; los controladores y la persistencia son adaptadores.

### Modelo de datos (tres colecciones)

Se usan tres colecciones MongoDB separadas, relacionadas por identificador (sin documentos embebidos):

| Colección | Campos | Relación |
|---|---|---|
| `franchises` | `id`, `name` | Raíz |
| `branches` | `id`, `name`, `franchiseId` | Pertenece a una franquicia |
| `products` | `id`, `name`, `stock`, `branchId` | Pertenece a una sucursal |

## Requisitos previos

- **Con Docker (recomendado):** Docker y Docker Compose.
- **Sin Docker (ejecución local):** Java 21, Maven y una instancia de MongoDB en ejecución.

## Cómo ejecutarlo con Docker

```bash
docker compose up --build
```

Esto levanta:

- `mongo` (MongoDB 7) con volumen persistente y healthcheck.
- `app` (la API), que espera a que Mongo esté saludable.

La API queda disponible en `http://localhost:8080` y Swagger UI en `http://localhost:8080/swagger-ui.html`.

## Cómo ejecutarlo sin Docker

1. Inicia MongoDB localmente (por defecto en `mongodb://localhost:27017`).
2. La aplicación usa el perfil `dev` por defecto. Para producción, activa el perfil `prod` y configura la URI de MongoDB.
3. Ejecuta la aplicación:

```bash
mvn spring-boot:run
```

O empaqueta y ejecuta el JAR:

```bash
mvn clean package -DskipTests
java -jar target/franquicias-api-0.0.1-SNAPSHOT.jar
```

## Variables de entorno

| Variable | Descripción | Valor por defecto |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Perfil de configuración de Spring | `dev` |
| `SERVER_PORT` | Puerto HTTP de la aplicación | `8080` |
| `SPRING_DATA_MONGODB_URI` | URI de conexión a MongoDB | `mongodb://localhost:27017/franquicias` (dev) / obligatoria en `prod`; Docker Compose usa `mongodb://mongo:27017/franquicias` |

No hay credenciales hardcodeadas en el repositorio. Para entornos con autenticación, define la URI completa mediante `SPRING_DATA_MONGODB_URI`.

Los valores compartidos están en `application.properties`; las opciones de cada entorno están en `application-dev.properties` y `application-prod.properties`. Para activar producción, define `SPRING_PROFILES_ACTIVE=prod` y `SPRING_DATA_MONGODB_URI` antes de iniciar la aplicación.

## Endpoints (`/api/v1`)

| Método | Endpoint | Descripción | Códigos |
|---|---|---|---|
| POST | `/api/v1/franchises` | Crear franquicia | 201, 400 |
| PATCH | `/api/v1/franchises/{franchiseId}` | Actualizar nombre de franquicia | 200, 400, 404 |
| POST | `/api/v1/franchises/{franchiseId}/branches` | Agregar sucursal a franquicia | 201, 400, 404 |
| PATCH | `/api/v1/branches/{branchId}` | Actualizar nombre de sucursal | 200, 400, 404 |
| POST | `/api/v1/branches/{branchId}/products` | Agregar producto a sucursal | 201, 400, 404 |
| DELETE | `/api/v1/branches/{branchId}/products/{productId}` | Eliminar producto de sucursal | 204, 404 |
| PATCH | `/api/v1/products/{productId}` | Actualizar nombre de producto | 200, 400, 404 |
| PATCH | `/api/v1/products/{productId}/stock` | Modificar stock de producto | 200, 400, 404 |
| GET | `/api/v1/franchises/{franchiseId}/top-stock-products` | Producto con más stock por sucursal | 200, 404 |

### Ejemplos curl

> Reemplaza `{franchiseId}`, `{branchId}` y `{productId}` por los IDs devueltos por la API.

Crear franquicia:

```bash
curl -X POST http://localhost:8080/api/v1/franchises \
  -H "Content-Type: application/json" \
  -d '{"name":"Franquicia Norte"}'
```

Actualizar nombre de franquicia:

```bash
curl -X PATCH http://localhost:8080/api/v1/franchises/{franchiseId} \
  -H "Content-Type: application/json" \
  -d '{"name":"Franquicia Centro"}'
```

Agregar sucursal a una franquicia:

```bash
curl -X POST http://localhost:8080/api/v1/franchises/{franchiseId}/branches \
  -H "Content-Type: application/json" \
  -d '{"name":"Sucursal Centro"}'
```

Actualizar nombre de sucursal:

```bash
curl -X PATCH http://localhost:8080/api/v1/branches/{branchId} \
  -H "Content-Type: application/json" \
  -d '{"name":"Sucursal Norte"}'
```

Agregar producto a una sucursal:

```bash
curl -X POST http://localhost:8080/api/v1/branches/{branchId}/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","stock":10}'
```

Actualizar nombre de producto:

```bash
curl -X PATCH http://localhost:8080/api/v1/products/{productId} \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop Pro"}'
```

Modificar stock de un producto:

```bash
curl -X PATCH http://localhost:8080/api/v1/products/{productId}/stock \
  -H "Content-Type: application/json" \
  -d '{"stock":25}'
```

Eliminar producto de una sucursal:

```bash
curl -X DELETE http://localhost:8080/api/v1/branches/{branchId}/products/{productId}
```

Consultar producto con más stock por sucursal:

```bash
curl http://localhost:8080/api/v1/franchises/{franchiseId}/top-stock-products
```

## Cómo ejecutar las pruebas

```bash
mvn clean verify
```

Las pruebas unitarias (JUnit 5 + Mockito + StepVerifier/WebTestClient) no requieren una instancia externa de MongoDB.

## Decisiones técnicas

- **¿Por qué WebFlux?** Para manejar las solicitudes de forma reactiva/no bloqueante de extremo a extremo (`Mono`/`Flux`), mejorando el uso de recursos ante concurrencia y manteniendo un modelo consistente con el driver reactivo de MongoDB.
- **¿Por qué MongoDB?** Porque su modelo de documentos y su driver reactivo encajan con el dominio (franquicias/sucursales/productos) y permiten persistencia flexible sin esquema rígido, manteniendo la cadena reactiva hasta la base de datos.
- **¿Por qué tres colecciones?** `franchises`, `branches` y `products` se separan para respetar los límites del agregado, evitar documentos embebidos que crezcan sin control y facilitar operaciones puntuales (renombrar, cambiar stock, eliminar producto, consultar top stock por sucursal) mediante referencias por ID.

## Mejoras futuras

- Autenticación y autorización.
- Paginación y filtros en listados.
- Operaciones de eliminación/consulta para franquicias y sucursales.
- Historial de movimientos de stock.
- Observabilidad (métricas/tracing) y pipeline CI/CD.
- Pruebas de integración con Testcontainers.
