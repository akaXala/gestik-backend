# Plan 10 — Archivos

## Archivos a crear / modificar
| Paquete (`com.ipn.mx`) | Clases |
|---|---|
| `archivo` | `domain/Archivo`, `repository/ArchivoRepository`, `dto/{ArchivoDTO, ArchivoDescargaDTO}`, `mapper/ArchivoMapper`, `service/{ArchivoService, ProcesadorArchivo}` e `impl/ArchivoServiceImpl`, `controller/ArchivoController` |
| `utilerias/exception` | `ConflictoException` (nueva); `GlobalExceptionHandler` la traduce a 409 y traduce `MissingServletRequestPartException`, `MultipartException` y `HttpMediaTypeNotSupportedException` a 400 |

`application.properties`: `spring.servlet.multipart.max-file-size=5MB`, `max-request-size=6MB`, `server.tomcat.max-swallow-size=20MB`. `GestikApplicationTests`: un `@MockitoBean`. Pruebas nuevas: `ArchivoServiceImplTest`. Sin cambios de esquema ni dependencias nuevas.

## Modelo: entidad y mapeo JPA
`Archivo` (`archivos`): columnas de CLAUDE.md §5.1. `contenido` es `byte[]` con `@JdbcTypeCode(SqlTypes.VARBINARY)` y `@Basic(fetch = LAZY)`; todas las columnas `updatable = false` salvo `activo_archivo`; `fecha_subida` además `insertable = false`. `@ManyToOne` LAZY opcionales a `OrdenServicio`, `FormatoEntrega` y `Empleado`.

## DTOs
- `ArchivoDTO`: metadatos de RF-10-05.
- `ArchivoDescargaDTO(nombre, tipoMime, contenido)`: solo entre servicio y controller.

## Lógica
- **`ProcesadorArchivo`** (clase final, métodos estáticos): detectar el tipo por magic bytes (enum interno con MIME y extensión), limpiar el nombre (RN-10-06) y calcular el SHA-256 con `MessageDigest` + `HexFormat`.
- **Subir:** folio activo (404) → archivo no vacío → tipo (400) → hash; si ya hay uno activo con ese hash en el folio → `ConflictoException` → `idEmpleado` activo (400) → `saveAndFlush` + `refresh` (para `fechaSubida`).
- **Listar:** folio activo (404) → consulta JPQL que construye `ArchivoDTO` directamente, **sin seleccionar `contenido`**.
- **Descargar y eliminar:** archivo activo y de un folio activo (404). Eliminar solo cambia `activo_archivo`.
- **Controller:** `@PostMapping(consumes = MULTIPART_FORM_DATA)` con `@RequestPart MultipartFile archivo` y `@RequestParam(required = false) Integer idEmpleado`; la descarga responde `byte[]` con `ContentDisposition.inline().filename(nombre, UTF_8)` y `X-Content-Type-Options: nosniff`.

## Decisiones técnicas (y alternativas descartadas)
- **Proyección en JPQL para listar:** sin mejora de bytecode, Hibernate ignora `LAZY` en un campo básico y cargaría todos los bytes.
- **Magic bytes propios** en lugar de Apache Tika: son tres firmas y no hace falta una dependencia.
- **`ConflictoException`** y no reutilizar `DataIntegrityViolationException`: el mensaje debe decir que el archivo está repetido.
- **`max-swallow-size`:** con el valor por defecto, Tomcat puede cortar la conexión antes de que el cliente reciba el 413.

## Riesgos
- El mapeo `BYTEA` en Yugabyte y el 413 detrás del proxy de Render solo se confirman en la verificación.
- Cada subida y descarga carga hasta 5 MB en memoria; con 512 MB de Render alcanza para el uso del avance.
- Hasta la spec 11, cualquiera con la URL puede subir y descargar comprobantes.

## Verificación
| CA | Cómo |
|---|---|
| 01 | `./mvnw -q verify` |
| 02–07 | Script HTTP contra el perfil `local` con archivos generados; filas y bytes con `psql`; Swagger por `/v3/api-docs` |
| 08 | `docker build`, `docker run --env-file .env` |
| 09 | Peticiones a Render tras el merge |

Las órdenes y entregas del script ya sirven como folios; los archivos de prueba quedan con borrado lógico hasta la limpieza pendiente.
