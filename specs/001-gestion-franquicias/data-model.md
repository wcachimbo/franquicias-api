# Data Model: Gestión de franquicias, sucursales y productos

**Feature**: [spec.md](./spec.md)

## Modelos de dominio (capa `domain`)

### Franchise

- **Campos**: `id` (String), `name` (String).
- **Relaciones**: contiene cero o más `Branch` referenciadas por `franchiseId`.
- **Reglas**: `name` obligatorio y no vacío.

### Branch

- **Campos**: `id` (String), `name` (String), `franchiseId` (String).
- **Relaciones**: pertenece a una sola `Franchise`; contiene cero o más `Product` referenciados por `branchId`.
- **Reglas**: `name` obligatorio y no vacío; `franchiseId` debe corresponder a una franquicia existente.

### Product

- **Campos**: `id` (String), `name` (String), `stock` (Integer).
- **Relaciones**: pertenece a una sola `Branch` referenciada por `branchId`.
- **Reglas**: `name` obligatorio y no vacío; `stock` entero mayor o igual a 0; `branchId` debe corresponder a una sucursal existente.

## Persistencia (capa `infrastructure`)

| Colección   | Documento | Campos                              |
|-------------|-----------|-------------------------------------|
| `franchises` | FranchiseDocument | `id`, `name`                  |
| `branches`   | BranchDocument   | `id`, `name`, `franchiseId`   |
| `products`   | ProductDocument  | `id`, `name`, `stock`, `branchId` |

- Los identificadores se generan en MongoDB y se exponen como `String`.
- No se añaden campos de auditoría, precios, categorías ni historial de stock.
- La consulta de mayor stock usa `findByFranchiseId` sobre `branches` y `findTopByBranchIdOrderByStockDescNameAsc` sobre `products`, combinando los resultados con `flatMap`.

## Reglas de validación

- `name`: obligatorio, no nulo y no vacío después de recortar espacios; se aplica en los DTOs de request con Bean Validation.
- `stock`: obligatorio al crear un producto y al modificarlo; entero mayor o igual a 0.
- Las referencias `franchiseId` y `branchId` se comprueban antes de crear la entidad hija; si no existen, se responde recurso no encontrado.
- La eliminación y las actualizaciones comprueban primero que la entidad referenciada exista.

## Integridad y relaciones

- Una sucursal no puede quedar huérfana: solo se crea dentro de una franquicia existente.
- Un producto no puede quedar huérfano: solo se crea dentro de una sucursal existente.
- Renombrar una franquicia, sucursal o producto no cambia sus relaciones.
- Eliminar un producto no afecta a la sucursal ni a los demás productos.
- No se eliminan franquicias ni sucursales.

## Transiciones de estado

No hay una máquina de estados. Las únicas mutaciones son:

- Alta de franquicia, sucursal y producto.
- Cambio de nombre de franquicia, sucursal y producto.
- Cambio de stock de producto.
- Baja de producto.

No se registra historial de movimientos de stock.

## Proyección derivada (solo lectura)

- `TopStockProduct`: `{ product: Product, branch: Branch }`, construida a partir de un producto y la sucursal a la que pertenece. No se persiste como colección propia.
- Las sucursales sin productos no generan elemento; el empate se resuelve con el orden `stock DESC, name ASC`.
