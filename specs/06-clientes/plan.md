# Plan 06 — Clientes y direcciones

## Archivos a crear / modificar
Todo en `com.ipn.mx.cliente`, con el patrón de la spec 05:

| Capa | Clases |
|---|---|
| `domain` | `Cliente`, `Direccion` |
| `repository` | `ClienteRepository`, `DireccionRepository` |
| `dto` | `ClienteDTO`, `CreateOrUpdateClienteDTO`, `DireccionDTO`, `CreateOrUpdateDireccionDTO` |
| `mapper` | `ClienteMapper`, `DireccionMapper` |
| `service` e `impl` | `ClienteService(Impl)`, `DireccionService(Impl)` |
| `controller` | `ClienteController`, `DireccionController` |

Se modifican `utilerias/TextoUtil` (método para opcionales) y `GestikApplicationTests` (dos `@MockitoBean`). Sin cambios en `pom.xml`, propiedades ni BD.

## Modelo: entidades y mapeo JPA
| Entidad (tabla) | Atributos y columnas |
|---|---|
| `Cliente` (`cliente`) | `idCliente` (`id_cliente`, IDENTITY), `nombre` (150), `empresa` (100, nullable), `telefono` (10), `correo` (120, nullable), `activoCliente` (`activo_cliente`) |
| `Direccion` (`direcciones`) | `idDireccion`, `direccion` (150), `colonia` (75), `ciudad` (75), `cp` (5), `referencias` (250, nullable), `activoDireccion`, `cliente` (`@ManyToOne(fetch = LAZY, optional = false)`, `id_cliente`, `updatable = false`) |

`Cliente` **no** lleva `@OneToMany`: las direcciones se consultan por su repositorio. Lombok sin `@Data`; `Serializable`.

## DTOs y validaciones
- Los dos `CreateOrUpdate…DTO` normalizan en el **constructor compacto** del `record` (RF-06-08): obligatorios con `TextoUtil.limpiar`, opcionales con `TextoUtil.limpiarOpcional` (en blanco → `null`). Así `@Size` y `@Pattern` validan el valor ya limpio.
- Obligatorios: `@NotBlank` + `@Size(max)`. `telefono`: `@NotNull`, `@Pattern("^[0-9]{10}$")`. `cp`: `@NotNull`, `@Pattern("^[0-9]{5}$")`.
- `correo`: `@Size(max = 120)` + `@Pattern("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")`, igual que el `CHECK` del SQL. `@Pattern` ignora `null`.
- `@Schema` con ejemplos válidos y mensajes en español.

## Lógica del servicio
- **Repositorios:** `findByActivoClienteTrue(Sort)`, `findByTelefonoAndActivoClienteTrue(telefono, Sort)`, `findByClienteIdClienteAndActivoDireccionTrue(idCliente, Sort)`, `findByIdDireccionAndClienteIdCliente(idDireccion, idCliente)`.
- **Cliente:** `findAll(String telefono)`: `null` → activos; si no son 10 dígitos, `ReglaNegocioException` (RN-06-05); si lo son, búsqueda exacta. El resto igual que en productos (`buscarActivo`, `saveAndFlush`, borrado lógico).
- **Dirección:** todos los métodos empiezan por `buscarClienteActivo(idCliente)` → 404 (RN-06-01). `buscarActiva(idCliente, idDireccion)` usa la consulta con dueño y filtra por activa → 404 «La dirección 3 no existe para el cliente 1» (RN-06-02).

## Decisiones técnicas (y alternativas descartadas)
- **Dos controllers y dos servicios** en vez de uno grande: cada grupo sale aparte en Swagger («Clientes», «Direcciones»).
- **Normalizar en el DTO** y no en el mapper (como en la spec 05): con `@Pattern`, un correo con espacios o vacío fallaría antes de llegar al mapper.
- **El dueño va en la consulta** (`…AndClienteIdCliente`) en vez de comparar en Java.

## Riesgos
- **Datos personales en logs:** los servicios no registran nada del cliente y el handler registra solo la ruta (sin `?telefono=`) y los nombres de campo.
- **Endpoints abiertos** hasta la spec 11 (S4).
- **Contexto de pruebas:** sin los `@MockitoBean` nuevos, `verify` falla.

## Verificación
| CA | Cómo |
|---|---|
| 01 | `./mvnw -q verify` |
| 02–08 | `curl` con perfil `local` contra la BD en la nube, con filas `ZZ-prueba-…` |
| 09 | `/v3/api-docs` y Swagger UI; `git grep` de imports en los controllers |
| 10 | `psql`: borrar filas `ZZ-prueba-…` y contar |
| 11 | `docker build` y `docker run --env-file .env` |
| 12 | `curl` a la URL de Render después del merge |
