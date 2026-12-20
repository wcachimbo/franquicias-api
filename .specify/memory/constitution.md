# Constitución del proyecto franquicias-api

API REST para administrar franquicias, sucursales y productos.

## Principios principales

### I. Programación reactiva

El proyecto DEBE desarrollarse con Java 21, Spring Boot 3 y WebFlux.

Todas las operaciones, desde los controladores hasta la base de datos, DEBEN trabajar de forma reactiva utilizando `Mono` y `Flux`.

NO SE DEBEN utilizar métodos u operaciones que bloqueen la ejecución de los procesos reactivos.

**Motivo:** Para aprovechar WebFlux, toda la aplicación debe trabajar de forma reactiva. Si una parte utiliza operaciones bloqueantes, puede afectar el rendimiento y la capacidad de atender varias solicitudes al mismo tiempo.

### II. Arquitectura hexagonal y código sencillo

El proyecto DEBE organizarse en tres capas:

- `domain`: contiene las reglas y modelos principales del negocio.
- `application`: contiene los casos de uso y define cómo se comunican las capas.
- `infrastructure`: contiene los controladores, repositorios y conexiones con servicios externos.

Las dependencias DEBEN seguir este orden:

`infrastructure` → `application` → `domain`.

La capa `domain` NO DEBE depender de Spring, MongoDB ni de otros frameworks.

NO SE DEBEN crear clases, capas o estructuras adicionales si no son necesarias para el funcionamiento del proyecto.

**Motivo:** Esta organización permite mantener las reglas del negocio separadas de las herramientas utilizadas para desarrollar la aplicación. También facilita los cambios y las pruebas.

### III. Base de datos MongoDB

El proyecto DEBE utilizar el driver reactivo de MongoDB.

Los repositorios DEBEN trabajar con `Mono` y `Flux`.

NO SE DEBEN utilizar consultas ni conexiones que bloqueen la ejecución de la aplicación.

**Motivo:** La conexión con MongoDB debe mantener el mismo funcionamiento reactivo que el resto de la aplicación.

### IV. Pruebas unitarias

Toda funcionalidad nueva o modificación importante DEBE incluir pruebas unitarias.

Se DEBEN utilizar:

- JUnit 5.
- Mockito.
- StepVerifier para probar los procesos reactivos.

Las pruebas DEBEN cubrir como mínimo:
- Casos exitosos.
- Casos de error.
- Resultados vacíos, cuando corresponda.

Las pruebas unitarias NO DEBEN necesitar una conexión a una base de datos MongoDB externa.

**Motivo:** Las pruebas permiten comprobar que el código funciona correctamente y que los cambios no dañan funcionalidades existentes.

### V. Validaciones y manejo de errores

Los datos recibidos por la API DEBEN validarse utilizando Bean Validation.

Los errores DEBEN manejarse desde un punto central de la aplicación y devolverse en un formato JSON uniforme.

Se DEBEN utilizar los siguientes códigos HTTP:

- `400`: datos incorrectos o validaciones fallidas.
- `404`: recurso no encontrado.
- `409`: conflicto con alguna regla del negocio.
- `500`: error interno no esperado.

Las respuestas NO DEBEN mostrar información interna, contraseñas, detalles técnicos ni trazas de errores.

**Motivo:** Todos los servicios deben responder los errores de la misma manera para facilitar su uso y mantenimiento.

### VI. Configuración y seguridad

Los valores que pueden cambiar según el ambiente DEBEN configurarse mediante variables de entorno.

Esto incluye:
- Dirección de conexión a MongoDB.
- Puerto de la aplicación.
- Usuarios y contraseñas.
- Otras configuraciones propias de cada ambiente.

NO SE DEBEN guardar contraseñas, tokens ni información sensible dentro del código o del repositorio Git.

El proyecto DEBE incluir un archivo `docker-compose.yml` para ejecutar la aplicación y MongoDB sin tener que configurar cada servicio manualmente.

**Motivo:** Esto permite ejecutar el proyecto en diferentes ambientes sin modificar el código y evita publicar información confidencial.

## Restricciones del proyecto

- La API solo administrará franquicias, sucursales y productos.
- No se agregarán funcionalidades o recursos que no estén definidos en los requerimientos.
- Se utilizarán obligatoriamente Java 21 y Spring Boot 3.
- La comunicación con los clientes será mediante endpoints REST.
- Todas las respuestas de la API serán en formato JSON.

## Flujo de desarrollo y calidad

- Los commits DEBEN seguir el formato convencional:
  - `feat:` para nuevas funcionalidades.
  - `fix:` para correcciones.
  - `docs:` para documentación.
  - `test:` para pruebas.
- Todo cambio DEBE pasar las pruebas unitarias antes de integrarse.
- En cada revisión de código se DEBE comprobar:
  - Que se cumplan los principios de esta constitución.
  - Que no existan operaciones bloqueantes.
  - Que no se publiquen contraseñas ni información sensible.
  - Que se respete la separación de las tres capas.
- Cualquier estructura o complejidad adicional DEBE tener una justificación.

## Gobierno del proyecto

Esta constitución define las reglas técnicas que DEBEN seguirse durante el desarrollo.

Si se necesita cambiar alguna regla, se DEBE presentar una propuesta explicando:

- Qué se quiere cambiar.
- Por qué se necesita el cambio.
- Qué partes del proyecto se verán afectadas.
- Cómo se realizará la adaptación.

Los cambios DEBEN ser aprobados antes de aplicarse.

El cumplimiento de estas reglas se revisará en cada Pull Request. Cualquier incumplimiento DEBE corregirse antes de integrar los cambios.

## Versionado de la constitución

- **MAJOR:** cambios importantes que eliminan o modifican reglas existentes.
- **MINOR:** incorporación de nuevas reglas o ampliación de las existentes.
- **PATCH:** correcciones de redacción, aclaraciones o ajustes que no cambian las reglas.

**Versión:** 1.0.0  
**Fecha de aprobación:** 2026-12-20  
**Última modificación:** 2026-12-20