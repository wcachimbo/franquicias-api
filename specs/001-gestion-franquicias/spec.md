## 1. Contexto del sistema

API backend para administrar franquicias, sus sucursales y los productos que ofrece cada sucursal, con su stock. Es consumida por clientes externos (aplicaciones o servicios).

## 2. Qué hace esta feature

Permite registrar y mantener franquicias, sucursales y productos, controlar el stock de cada producto y consultar cuál es el producto con más stock en cada sucursal de una franquicia.

## 3. Actor

Administrador de franquicias: consume la API para gestionar la información. No hay autenticación en esta versión.

## 4. Casos de uso

### CU-01 Crear franquicia

- **Descripción breve**: Registra una nueva franquicia con su nombre.
- **Entradas**: Nombre de la franquicia.
- **Resultado esperado**: La franquicia queda registrada y se devuelve su identificador y nombre.
- **Errores posibles**: Nombre ausente o vacío.

### CU-02 Agregar sucursal a una franquicia

- **Descripción breve**: Agrega una sucursal con nombre a una franquicia existente.
- **Entradas**: Identificador de la franquicia y nombre de la sucursal.
- **Resultado esperado**: La sucursal queda asociada a la franquicia y se devuelve su identificador y nombre.
- **Errores posibles**: Franquicia no encontrada; nombre ausente o vacío.

### CU-03 Agregar producto a una sucursal

- **Descripción breve**: Registra un producto ofertado por una sucursal existente.
- **Entradas**: Identificador de la sucursal, nombre del producto y stock (número entero mayor o igual a 0).
- **Resultado esperado**: El producto queda asociado a la sucursal con su nombre y stock.
- **Errores posibles**: Sucursal no encontrada; nombre ausente o vacío; stock negativo o no entero.

### CU-04 Eliminar producto de una sucursal

- **Descripción breve**: Quita un producto del catálogo de una sucursal.
- **Entradas**: Identificador de la sucursal e identificador del producto.
- **Resultado esperado**: El producto deja de pertenecer a esa sucursal.
- **Errores posibles**: Sucursal no encontrada; producto no encontrado en la sucursal.

### CU-05 Modificar el stock de un producto

- **Descripción breve**: Cambia la cantidad de stock de un producto existente.
- **Entradas**: Identificador del producto y nuevo stock (número entero mayor o igual a 0).
- **Resultado esperado**: El producto conserva su nombre y su sucursal, con el nuevo stock.
- **Errores posibles**: Producto no encontrado; stock negativo o no entero.

### CU-06 Consultar el producto con más stock por sucursal de una franquicia

- **Descripción breve**: Obtiene, para una franquicia, el producto con más stock de cada una de sus sucursales.
- **Entradas**: Identificador de la franquicia.
- **Resultado esperado**: Listado con un producto por sucursal que tenga productos, indicando a qué sucursal pertenece. Las sucursales sin productos no aparecen.
- **Errores posibles**: Franquicia no encontrada.

### CU-07 Actualizar el nombre de una franquicia

- **Descripción breve**: Cambia el nombre de una franquicia existente.
- **Entradas**: Identificador de la franquicia y nuevo nombre.
- **Resultado esperado**: La franquicia conserva sus sucursales con el nuevo nombre.
- **Errores posibles**: Franquicia no encontrada; nombre ausente o vacío.

### CU-08 Actualizar el nombre de una sucursal

- **Descripción breve**: Cambia el nombre de una sucursal existente.
- **Entradas**: Identificador de la sucursal y nuevo nombre.
- **Resultado esperado**: La sucursal conserva sus productos y su franquicia con el nuevo nombre.
- **Errores posibles**: Sucursal no encontrada; nombre ausente o vacío.

### CU-09 Actualizar el nombre de un producto

- **Descripción breve**: Cambia el nombre de un producto existente.
- **Entradas**: Identificador del producto y nuevo nombre.
- **Resultado esperado**: El producto conserva su stock y su sucursal con el nuevo nombre.
- **Errores posibles**: Producto no encontrado; nombre ausente o vacío.

## 5. APIs (bajo /api/v1)

### POST /api/v1/franchises

- **Propósito**: Crear una franquicia (CU-01).
- **Datos de entrada**: Nombre de la franquicia.
- **Respuesta**: Franquicia creada con su identificador y nombre.
- **Códigos de estado esperados**: `201` creada; `400` nombre ausente o vacío.

### PATCH /api/v1/franchises/{franchiseId}

- **Propósito**: Actualizar el nombre de una franquicia (CU-07).
- **Datos de entrada**: Identificador de la franquicia y nuevo nombre.
- **Respuesta**: Franquicia actualizada.
- **Códigos de estado esperados**: `200` actualizada; `400` nombre ausente o vacío; `404` franquicia no encontrada.

### POST /api/v1/franchises/{franchiseId}/branches

- **Propósito**: Agregar una sucursal a una franquicia (CU-02).
- **Datos de entrada**: Identificador de la franquicia y nombre de la sucursal.
- **Respuesta**: Sucursal creada con su identificador y nombre, asociada a la franquicia.
- **Códigos de estado esperados**: `201` creada; `400` nombre ausente o vacío; `404` franquicia no encontrada.

### PATCH /api/v1/branches/{branchId}

- **Propósito**: Actualizar el nombre de una sucursal (CU-08).
- **Datos de entrada**: Identificador de la sucursal y nuevo nombre.
- **Respuesta**: Sucursal actualizada.
- **Códigos de estado esperados**: `200` actualizada; `400` nombre ausente o vacío; `404` sucursal no encontrada.

### POST /api/v1/branches/{branchId}/products

- **Propósito**: Agregar un producto a una sucursal (CU-03).
- **Datos de entrada**: Identificador de la sucursal, nombre del producto y stock.
- **Respuesta**: Producto creado con su identificador, nombre y stock.
- **Códigos de estado esperados**: `201` creado; `400` nombre o stock inválidos; `404` sucursal no encontrada.

### PATCH /api/v1/products/{productId}

- **Propósito**: Actualizar el nombre de un producto (CU-09).
- **Datos de entrada**: Identificador del producto y nuevo nombre.
- **Respuesta**: Producto actualizado.
- **Códigos de estado esperados**: `200` actualizado; `400` nombre ausente o vacío; `404` producto no encontrado.

### PATCH /api/v1/products/{productId}/stock

- **Propósito**: Modificar el stock de un producto (CU-05).
- **Datos de entrada**: Identificador del producto y nuevo stock.
- **Respuesta**: Producto actualizado con su nuevo stock.
- **Códigos de estado esperados**: `200` actualizado; `400` stock inválido; `404` producto no encontrado.

### DELETE /api/v1/branches/{branchId}/products/{productId}

- **Propósito**: Eliminar un producto de una sucursal (CU-04).
- **Datos de entrada**: Identificador de la sucursal e identificador del producto.
- **Respuesta**: Sin contenido.
- **Códigos de estado esperados**: `204` eliminado; `404` sucursal o producto no encontrado.

### GET /api/v1/franchises/{franchiseId}/top-stock-products

- **Propósito**: Consultar el producto con más stock por sucursal de una franquicia (CU-06).
- **Datos de entrada**: Identificador de la franquicia.
- **Respuesta**: Listado con un producto por sucursal que tenga productos, indicando a qué sucursal pertenece. El listado es vacío si la franquicia no tiene sucursales con productos.
- **Códigos de estado esperados**: `200` consulta exitosa; `404` franquicia no encontrada.

## 6. Reglas de dominio

- Los nombres son obligatorios y no pueden estar vacíos.
- El stock es un número entero mayor o igual a 0.
- Una sucursal pertenece a una sola franquicia, y un producto a una sola sucursal.
- Si la franquicia, sucursal o producto referenciado no existe, se responde recurso no encontrado.
- En la consulta de mayor stock, se devuelve un producto por sucursal indicando a qué sucursal pertenece. Si una sucursal no tiene productos, no aparece en el resultado. Si hay empate, se devuelve uno de forma consistente.

## 7. Entidad principal

Franchise (nombre) es la entidad principal; contiene Branch (nombre) y cada Branch contiene Product (nombre, stock).

## 8. Límites (qué NO incluye esta feature)

- Autenticación y autorización.
- Paginación y filtros.
- Eliminar o consultar franquicias y sucursales.
- Historial de movimientos de stock.
- Precios, categorías o cualquier otro atributo del producto.
- Interfaz de usuario.
