# Plan 16 — Historial de cambios de los folios

## Archivos a crear / modificar
| Archivo | Cambio |
|---|---|
| `db/gestik.sql` | `CREATE TABLE historial_folio` + 2 índices, después de `archivos` (el `GRANT SELECT ON ALL TABLES` del final ya la cubre al correr el script completo) |
| `historial/domain/HistorialFolio.java` | Entidad nueva |
| `historial/domain/AccionHistorial.java` | Constantes de `accion`: `Creación`, `Edición`, `Técnicos`, `Cliente`, `Dirección` |
| `historial/domain/CambiosConverter.java` | `AttributeConverter<List<CambioDTO>, String>` con Jackson |
| `historial/dto/CambioDTO.java`, `HistorialDTO.java` | `record`s con `@Schema` |
| `historial/repository/HistorialFolioRepository.java` | Consultas por orden y por entrega, de la más reciente a la más antigua |
| `historial/service/ComparadorFolio.java` | Clase `final` estática: arma la lista de cambios entre dos DTO (orden, entrega, técnicos, cliente, dirección) |
| `historial/service/HistorialService.java` + `impl/HistorialServiceImpl.java` | Registrar y consultar |
| `historial/controller/HistorialController.java` | `GET /ordenes-servicio/{id}/historial` y `GET /entregas/{id}/historial`, con Swagger |
| `OrdenServicioServiceImpl`, `EntregaServiceImpl` | Registrar `Creación`, `Edición` y `Técnicos` |
| `ClienteServiceImpl`, `DireccionServiceImpl` | Registrar `Cliente` y `Dirección` en los folios activos afectados |
| `OrdenServicioRepository`, `FormatoEntregaRepository` | `findByClienteIdClienteAndActivo…True` y `findByDireccionIdDireccionAndActivo…True` |
| Pruebas | `ComparadorFolioTest`, `HistorialServiceImplTest`; `@Mock HistorialService` y casos nuevos en `OrdenServicioServiceImplTest` y `EntregaServiceImplTest`; un caso de 401 en `SecurityConfigTest` |

## Modelo
```sql
CREATE TABLE historial_folio (
    id_historial SERIAL PRIMARY KEY,
    id_orden     INT REFERENCES orden_servicio(id_orden),
    id_entrega   INT REFERENCES formato_entrega(id_entrega),
    id_usuario   INT         NOT NULL REFERENCES usuarios(id_usuario),
    fecha        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accion       VARCHAR(20) NOT NULL CHECK (accion IN ('Creación', 'Edición', 'Técnicos', 'Cliente', 'Dirección')),
    cambios      JSONB       NOT NULL DEFAULT '[]',
    CHECK ((id_orden IS NOT NULL) <> (id_entrega IS NOT NULL))
);
CREATE INDEX idx_historial_orden   ON historial_folio(id_orden);
CREATE INDEX idx_historial_entrega ON historial_folio(id_entrega);
```
- Sin `ON DELETE CASCADE`: las bajas son lógicas y el historial no se borra (RN-16-06).
- Entidad: `idOrden` e `idEntrega` como `Integer` (no hace falta navegar al folio); `@ManyToOne(fetch = LAZY) Usuario usuario`; `fecha` con `insertable = false, updatable = false` (la pone la BD), se relee con `refresh` solo si se necesita (no hace falta al registrar).
- `cambios`: `List<CambioDTO>` con `@Convert(converter = CambiosConverter.class)` y `@ColumnTransformer(write = "?::jsonb")`. Así la columna es JSONB, consultable desde `psql`, y no depende del soporte JSON de Hibernate para Jackson 3.

## DTOs
- `CambioDTO(String campo, String antes, String despues)`; `antes` o `despues` pueden ser `null` (dato vacío).
- `HistorialDTO(Integer idHistorial, LocalDateTime fecha, String accion, String nombreUsuario, String nombreEmpleado, List<CambioDTO> cambios)`.

## Lógica
**ComparadorFolio** (sin Spring): una lista de `(etiqueta, función DTO → texto)` por tipo de folio, y una función que devuelve solo los pares distintos (`Objects.equals`).
- Texto: fechas `toString()` (ISO); hora `HH:mm`; importes `setScale(2).toPlainString()`; tasas de IVA como porcentaje (`16 %`); `null` y cadena vacía → `null`.
- Listas, un renglón por elemento, unidos con `\n`:
  - pantalla: `32-43: muro firme 1200.00, plafón falso 0.00, techo 0.00, desmontaje 0.00`;
  - material, soporte y producto: `2 × NB-X200 a $199.99`;
  - técnicos: nombres en el orden de la BD (`@OrderBy("idEmpleado")`).
- Las filas hijas cambian de id en cada `PUT`, pero el texto no incluye ids; si nada cambió, el texto es el mismo y no hay cambio (RN-16-03).
- Cliente: nombre, empresa, teléfono y correo. Dirección: el texto de `DireccionMapper.textoDireccion` y, aparte, las referencias.

**HistorialServiceImpl**
- `registrarOrden(Integer idOrden, String accion, List<CambioDTO> cambios)` y `registrarEntrega(...)`: si la acción no es `Creación` y `cambios` está vacío, no hace nada. Usuario: `SecurityContextHolder` → `usuarioRepository.findByNombreUsuario`. Guarda con `save` (la transacción es la del servicio que llama, RN-16-05).
- `registrarCliente(Integer idCliente, List<CambioDTO>)` y `registrarDireccion(Integer idDireccion, List<CambioDTO>)`: buscan las órdenes y entregas activas del cliente o de la dirección y guardan una entrada por folio.
- `findByOrden(id)` / `findByEntrega(id)`: primero comprueban que el folio exista y esté activo (404 si no, RN-16-07); luego leen las entradas con `JOIN FETCH` del usuario, ordenadas por `fecha DESC, idHistorial DESC`, y buscan el empleado de cada usuario (`EmpleadoRepository.findByUsuarioIdUsuario`; las listas son cortas).

**Servicios de folios**
- `save`: tras guardar, `registrarOrden(id, CREACION, List.of())`.
- `update`: `antes = convertirADTO(orden)` **antes** de `aplicar`; al final `despues = convertirADTO(guardada)`; `registrarOrden(id, EDICION, ComparadorFolio.orden(antes, despues))`. Igual en entregas.
- `asignarTecnicos`: lista de nombres antes y después; `registrarOrden(id, TECNICOS, …)`.
- `ClienteServiceImpl.update` y `DireccionServiceImpl.update`: DTO antes y después, y `registrarCliente` / `registrarDireccion`.

## Decisiones técnicas
- **Registro en la aplicación, no con triggers:** solo la aplicación sabe qué usuario hizo la petición, y así los valores quedan como texto legible (nombres de los catálogos).
- **Comparar los DTO de respuesta**, que ya traen los nombres y los totales que calcula la BD; no se compara la entidad campo por campo.
- **JSONB en una sola tabla** en lugar de una tabla hija de cambios: un `CREATE TABLE`, se lee entero y nunca se consulta por campo. Descartado: el mapeo `SqlTypes.JSON` de Hibernate (depende del `FormatMapper` y de la versión de Jackson).
- `HistorialController` aparte, como `ArchivoController`, para no mezclar el historial en los controladores de los folios.

## Riesgos
- `antes` tiene que armarse antes de `aplicar`, porque `aplicar` vacía las colecciones de la entidad; los `record` copian las listas con `toList()`, así que la foto no cambia.
- `@ColumnTransformer` con `?::jsonb` en Yugabyte: se prueba en local en cuanto exista la tabla. Plan B: columna `TEXT`, avisando antes.
- La creación de la tabla es en la BD compartida (local y Render usan la misma); solo se agrega, sin `DROP`.

## Verificación
- Local (perfil `local`, misma BD de Yugabyte) con `curl`, con usuarios de prueba de `docs/ACCESOS.md`: crear, editar, técnicos, cliente y dirección, y consultar el historial (CA-16-01…09). `psql` para ver la columna JSONB y que un `PUT` con error no deja fila.
- Sonar local, Docker y, tras el merge, Render (CA-16-10).
- Los datos de prueba se dan de baja al terminar.
