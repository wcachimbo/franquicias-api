# Franquicias API

API REST reactiva para administrar franquicias, sus sucursales y los productos ofertados en cada sucursal, incluyendo el control de stock y la consulta del producto con mayor stock por sucursal.

> Proyecto desarrollado con enfoque de desarrollo guiado por especificaciones (Spec Kit) y asistencia de IA. La especificación, el plan técnico y la lista de tareas están en la carpeta `specs/`, y los principios del proyecto en `.specify/memory/constitution.md`. El código generado fue revisado y ajustado manualmente.

## Descripción del proyecto

El sistema permite:

- Crear franquicias y actualizar su nombre.
- Agregar sucursales a una franquicia y actualizar su nombre.
- Agregar productos a una sucursal, actualizar su nombre, modificar su stock y eliminarlos.
- Consultar, para una franquicia, el producto con más stock de cada sucursal que tenga productos.

La API se expone bajo `/api/v1`, responde en JSON y no requiere autenticación en esta versión.

**API desplegada en AWS:** https://fr-6a3ef098616e466aaf1cde3e38e0a22c.ecs.us-east-1.on.aws

- Swagger UI: https://fr-6a3ef098616e466aaf1cde3e38e0a22c.ecs.us-east-1.on.aws/swagger-ui.html
- Health check: https://fr-6a3ef098616e466aaf1cde3e38e0a22c.ecs.us-east-1.on.aws/actuator/health

## Tecnologías

- Java 21
- Spring Boot 3 (WebFlux)
- Spring Data Reactive MongoDB
- Spring Boot Actuator (health check)
- Maven
- MongoDB 7 (local con Docker) y MongoDB Atlas (nube)
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, Reactor Test, WebTestClient
- Docker y Docker Compose
- AWS: Amazon ECR, Amazon ECS Express Mode (Fargate), Systems Manager Parameter Store y CloudWatch Logs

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

No hay credenciales hardcodeadas en el repositorio. Para entornos con autenticación (por ejemplo MongoDB Atlas), define la URI completa mediante `SPRING_DATA_MONGODB_URI`.

Para probar localmente contra una base remota, copia `.env.example` a `.env`, completa tus credenciales y ejecuta la imagen con `--env-file`:

```bash
cp .env.example .env
docker run --rm -p 8080:8080 --env-file .env franquicias-api:v1
```

El archivo `.env` está en `.gitignore` y nunca se sube al repositorio. En AWS, la URI se inyecta desde Parameter Store.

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

Además, `GET /actuator/health` expone el estado de la aplicación (lo usa el balanceador de carga en AWS).

### Ejemplos curl

> Reemplaza `{franchiseId}`, `{branchId}` y `{productId}` por los IDs devueltos por la API. Para probar la versión desplegada, cambia `http://localhost:8080` por la URL pública. En PowerShell, usa `curl.exe` en lugar de `curl`.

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

## Despliegue en AWS

La API está desplegada en AWS con MongoDB Atlas como base de datos:

| Pieza | Servicio |
|---|---|
| Imagen Docker | Amazon ECR |
| Ejecución | Amazon ECS Express Mode (Fargate + Application Load Balancer) |
| Base de datos | MongoDB Atlas (cluster gratuito M0, AWS us-east-1) |
| Secreto de conexión | AWS Systems Manager Parameter Store (SecureString) |
| Logs | Amazon CloudWatch Logs |

### Cómo se despliega

1. Construir la imagen para `linux/amd64` y subirla a ECR (reemplaza `<ACCOUNT_ID>` por el ID de tu cuenta de AWS):

```bash
docker build --platform linux/amd64 -t franquicias-api:v1 .
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com
docker tag franquicias-api:v1 <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/franquicias-api:v1
docker push <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/franquicias-api:v1
```

2. Guardar la URI de MongoDB Atlas como parámetro `SecureString` en Parameter Store (por ejemplo, `/franquicias/mongodb-uri`).
3. Crear el servicio en ECS Express Mode con la imagen, arquitectura `x86_64`, puerto `8080`, health check `/actuator/health` y la variable `SPRING_DATA_MONGODB_URI` de tipo *Secret* apuntando al parámetro. El rol de ejecución de la tarea necesita el permiso `ssm:GetParameters` sobre ese parámetro.
4. Para desplegar una versión nueva: construir y subir la imagen con una etiqueta nueva (`v2`, `v3`, ...) y actualizar el servicio con el nuevo `Image URI`. ECS reemplaza la tarea una vez que el health check pasa.

## Cómo ejecutar las pruebas

```bash
mvn clean verify
```

Las pruebas unitarias (JUnit 5 + Mockito + StepVerifier/WebTestClient) no requieren una instancia externa de MongoDB.

## Decisiones técnicas

- **¿Por qué WebFlux?** Para manejar las solicitudes de forma reactiva/no bloqueante de extremo a extremo (`Mono`/`Flux`), mejorando el uso de recursos ante concurrencia y manteniendo un modelo consistente con el driver reactivo de MongoDB.
- **¿Por qué MongoDB?** Porque su modelo de documentos y su driver reactivo encajan con el dominio (franquicias/sucursales/productos) y permiten persistencia flexible sin esquema rígido, manteniendo la cadena reactiva hasta la base de datos.
- **¿Por qué tres colecciones?** `franchises`, `branches` y `products` se separan para respetar los límites del agregado, evitar documentos embebidos que crezcan sin control y facilitar operaciones puntuales (renombrar, cambiar stock, eliminar producto, consultar top stock por sucursal) mediante referencias por ID.
- **¿Por qué ECS Express Mode?** Permite desplegar la imagen Docker existente sin cambiar el código, y crea automáticamente el balanceador, los grupos de seguridad, el escalado y los logs. La conexión a la base de datos se guarda como secreto cifrado en Parameter Store y no queda visible en la definición de la tarea.

## Mejoras futuras

- Autenticación y autorización.
- Paginación y filtros en listados.
- Operaciones de eliminación/consulta para franquicias y sucursales.
- Historial de movimientos de stock.
- Observabilidad (métricas y tracing).
- Pipeline CI/CD con GitHub Actions (construcción, imagen a ECR y despliegue automático).
- Infraestructura como código con Terraform.
- Restringir el acceso de red a Atlas (PrivateLink).
- Pruebas de integración con Testcontainers.
