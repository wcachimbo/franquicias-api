# Contrato de API v1 (`/api/v1`)

**Feature**: [../spec.md](../spec.md) | **Modelo**: [../data-model.md](../data-model.md)

Base path: `/api/v1`. No se requiere autenticación en esta versión. Todas las respuestas usan JSON, salvo `204` (sin contenido).

## Esquemas compartidos

### NameRequest

```json
{ "name": "Franquicia Norte" }
```

`name`: obligatorio, no nulo y no vacío. Se usa para crear y renombrar franquicias, sucursales y productos.

### ProductRequest

```json
{ "name": "Laptop", "stock": 10 }
```

`name`: obligatorio y no vacío. `stock`: entero mayor o igual a 0.

### StockRequest

```json
{ "stock": 25 }
```

`stock`: entero mayor o igual a 0.

### FranchiseResponse

```json
{ "id": "f1", "name": "Franquicia Norte" }
```

### BranchResponse

```json
{ "id": "b1", "name": "Centro", "franchiseId": "f1" }
```

### ProductResponse

```json
{ "id": "p1", "name": "Laptop", "stock": 10, "branchId": "b1" }
```

### TopStockProductResponse

```json
{
  "product": { "id": "p2", "name": "Mouse", "stock": 25, "branchId": "b1" },
  "branch": { "id": "b1", "name": "Centro", "franchiseId": "f1" }
}
```

### ErrorResponse

```json
{
  "timestamp": "2026-12-20T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Franquicia no encontrada",
  "path": "/api/v1/franchises/f999"
}
```

No incluye trazas de error ni detalles internos. Códigos posibles: `400` validación, `404` recurso no encontrado, `409` conflicto de negocio, `500` error inesperado.

## Endpoints

### POST /api/v1/franchises

- **Propósito**: Crear una franquicia (CU-01).
- **Entrada**: `NameRequest`.
- **Respuesta**: `201` con `FranchiseResponse`.
- **Errores**: `400` nombre inválido; `500` error inesperado.

### PATCH /api/v1/franchises/{franchiseId}

- **Propósito**: Actualizar el nombre de una franquicia (CU-07).
- **Entrada**: `franchiseId` en la ruta y `NameRequest`.
- **Respuesta**: `200` con `FranchiseResponse`.
- **Errores**: `400` nombre inválido; `404` franquicia no encontrada; `500` error inesperado.

### POST /api/v1/franchises/{franchiseId}/branches

- **Propósito**: Agregar una sucursal a una franquicia (CU-02).
- **Entrada**: `franchiseId` en la ruta y `NameRequest`.
- **Respuesta**: `201` con `BranchResponse`.
- **Errores**: `400` nombre inválido; `404` franquicia no encontrada; `500` error inesperado.

### PATCH /api/v1/branches/{branchId}

- **Propósito**: Actualizar el nombre de una sucursal (CU-08).
- **Entrada**: `branchId` en la ruta y `NameRequest`.
- **Respuesta**: `200` con `BranchResponse`.
- **Errores**: `400` nombre inválido; `404` sucursal no encontrada; `500` error inesperado.

### POST /api/v1/branches/{branchId}/products

- **Propósito**: Agregar un producto a una sucursal (CU-03).
- **Entrada**: `branchId` en la ruta y `ProductRequest`.
- **Respuesta**: `201` con `ProductResponse`.
- **Errores**: `400` nombre o stock inválidos; `404` sucursal no encontrada; `500` error inesperado.

### PATCH /api/v1/products/{productId}

- **Propósito**: Actualizar el nombre de un producto (CU-09).
- **Entrada**: `productId` en la ruta y `NameRequest`.
- **Respuesta**: `200` con `ProductResponse`.
- **Errores**: `400` nombre inválido; `404` producto no encontrado; `500` error inesperado.

### PATCH /api/v1/products/{productId}/stock

- **Propósito**: Modificar el stock de un producto (CU-05).
- **Entrada**: `productId` en la ruta y `StockRequest`.
- **Respuesta**: `200` con `ProductResponse`.
- **Errores**: `400` stock inválido; `404` producto no encontrado; `500` error inesperado.

### DELETE /api/v1/branches/{branchId}/products/{productId}

- **Propósito**: Eliminar un producto de una sucursal (CU-04).
- **Entrada**: `branchId` y `productId` en la ruta.
- **Respuesta**: `204` sin contenido.
- **Errores**: `404` sucursal o producto no encontrado; `500` error inesperado.

### GET /api/v1/franchises/{franchiseId}/top-stock-products

- **Propósito**: Consultar el producto con más stock por sucursal de una franquicia (CU-06).
- **Entrada**: `franchiseId` en la ruta.
- **Respuesta**: `200` con un arreglo de `TopStockProductResponse`; arreglo vacío si la franquicia no tiene sucursales con productos.
- **Errores**: `404` franquicia no encontrada; `500` error inesperado.
