# Quickstart: Gestión de franquicias, sucursales y productos

**Feature**: [spec.md](./spec.md) | **Contrato**: [contracts/api-v1.md](./contracts/api-v1.md) | **Datos**: [data-model.md](./data-model.md)

## Prerrequisitos

- JDK 21 y Maven.
- Docker y Docker Compose para el arranque con MongoDB incluido.

## Comandos

```bash
mvn test
mvn package -DskipTests
docker compose up --build
```

La aplicación queda disponible en `http://localhost:8080` por defecto. La documentación interactiva se publica en la ruta configurada en `springdoc.swagger-ui.path`.

Variables de entorno:

- `SPRING_PROFILES_ACTIVE`: perfil de configuración, `dev` por defecto; usa `prod` para producción.
- `SERVER_PORT`: puerto de la aplicación, valor por defecto `8080`.
- `SPRING_DATA_MONGODB_URI`: URI de MongoDB, valor por defecto `mongodb://mongo:27017/franquicias` en `docker-compose` y `mongodb://localhost:27017/franquicias` en `dev`; obligatoria en `prod`.

## Validación end-to-end

Los siguientes pasos comprueban los nueve casos de uso. Los formatos de request y response están en [contracts/api-v1.md](./contracts/api-v1.md) y las reglas en [data-model.md](./data-model.md).

1. **Crear franquicia** — `POST /api/v1/franchises` con `{"name":"Franquicia Norte"}` → `201`; guardar el `id` devuelto.
2. **Agregar sucursal** — `POST /api/v1/franchises/{franchiseId}/branches` con `{"name":"Centro"}` → `201`; guardar el `id`.
3. **Agregar productos** — `POST /api/v1/branches/{branchId}/products` con `{"name":"Laptop","stock":10}` y con `{"name":"Mouse","stock":25}` → `201` en ambos casos.
4. **Modificar stock** — `PATCH /api/v1/products/{productId}/stock` con `{"stock":30}` → `200` con el nuevo stock.
5. **Consultar mayor stock** — `GET /api/v1/franchises/{franchiseId}/top-stock-products` → `200` con un elemento para "Centro" cuyo producto es "Mouse". Una sucursal creada sin productos no aparece en el listado.
6. **Actualizar nombres** — `PATCH` sobre franquicia, sucursal y producto con `{"name":"Nuevo nombre"}` → `200` en los tres casos, sin perder las relaciones.
7. **Eliminar producto** — `DELETE /api/v1/branches/{branchId}/products/{productId}` → `204`; la consulta del paso 5 ya no devuelve ese producto.
8. **Validar errores** — enviar `{"name":"  "}` → `400`; usar un `franchiseId` inexistente en la consulta → `404`. El cuerpo de error sigue el esquema `ErrorResponse` del contrato.

## Resultado esperado

- Todos los pasos devuelven el código indicado y las respuestas respetan los esquemas del contrato.
- No se requiere configuración manual adicional para levantar la aplicación y MongoDB con `docker compose up --build`.
- Las pruebas unitarias (`mvn test`) pasan sin conexión a una instancia externa de MongoDB.
