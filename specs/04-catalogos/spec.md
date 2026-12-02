# Spec 04 ⚡ — Catálogos (CRUD)
**Estado:** Verificada · **Modo:** rápido (spec, plan y tareas en este archivo, una sola aprobación) · **Rúbrica:** Lógica de negocio con CRUD de todas las entidades (15), Swagger UI (10) · **Depende de:** Specs 01 y 02

# 1. Spec

## Objetivo
Exponer el CRUD de los seis catálogos de apoyo: sucursales, métodos de pago, medios de contacto, estatus de pago, disponibilidades de soporte y roles. Son los datos que las órdenes, las entregas y el personal (specs 06 a 09) usan en sus listas desplegables. También es el primer módulo con la estructura completa `controller / service / repository / domain / dto / mapper`, que las siguientes specs copian.

## Historias de usuario
- Como vendedor quiero consultar métodos de pago, medios de contacto y estatus de pago, para llenar una orden o entrega sin escribir texto libre.
- Como administrador quiero crear, renombrar y dar de baja elementos de cada catálogo, para mantenerlos al día sin tocar la BD.
- Como profesor quiero ver los seis CRUD en Swagger con ejemplos que funcionan, para evaluar el criterio de CRUD de todas las entidades.

## Requisitos funcionales
- **RF-04-01:** Para cada catálogo DEBEN existir los cinco endpoints del contrato (listar, consultar, crear, actualizar, eliminar) bajo `/api/v1/gestik/<recurso>`.
- **RF-04-02:** Los listados DEBEN devolver **solo registros activos** y una lista vacía es `200 []`, nunca 404.
- **RF-04-03:** `GET /{id}` de un registro inexistente **o inactivo** DEBE responder 404 con el mensaje «La/El <entidad> <id> no existe».
- **RF-04-04:** `POST` DEBE responder 201 con `MensajeResponse` cuyo `datos` es el registro creado (con su id). `PUT` DEBE responder 200 con `MensajeResponse` y el registro actualizado. `DELETE` DEBE responder 204 sin cuerpo.
- **RF-04-05:** En `sucursales`, `metodo_pago`, `medio_contacto` y `roles`, `DELETE` DEBE ser **borrado lógico** (`activo_* = false`). Un `DELETE` repetido responde 404.
- **RF-04-06:** `estatus_pago` y `disponibilidad_soporte` **no tienen columna de activo** (ver S1): su `DELETE` borra la fila; si otra tabla la usa, DEBE responder 409 y la fila queda intacta.
- **RF-04-07:** Un nombre repetido DEBE responder 409 (la restricción `UNIQUE` de la BD), con solo la primera línea del mensaje del driver (spec 02), tanto en `POST` como en `PUT`.
- **RF-04-08:** Los DTO de entrada DEBEN validar longitud y vacío con mensajes en español; los largos coinciden con las columnas (sucursal 120, método de pago 50, medio de contacto 50, estatus de pago 30, disponibilidad 30, rol 50). El texto se guarda sin espacios al inicio ni al final.
- **RF-04-09:** `sucursales` DEBE exponer `prefijoFolio` y `folioUltimo` solo en la respuesta. `prefijoFolio` solo se indica al **crear** (dos letras mayúsculas) y no cambia con `PUT`; `folio_ultimo` es del trigger y nunca se escribe desde la app.
- **RF-04-10:** Todos los endpoints DEBEN estar documentados en Swagger (`@Tag`, `@Operation`, `@ApiResponses` con todos sus códigos, `@Parameter` en `{id}`) con `@Schema` y ejemplos válidos en los DTO, y llevar encima el comentario con la URL de prueba (CLAUDE.md §4.3, §6.3).

## Reglas de negocio
- **RN-04-01:** El controller no tiene `try/catch` ni conoce repositorios; toda la lógica vive en el servicio.
- **RN-04-02:** `update` y `delete` primero buscan el registro activo (si no existe, 404) y después lo modifican.
- **RN-04-03:** Nunca se modifica `folio_ultimo`, y el prefijo de una sucursal es inmutable una vez creada.
- **RN-04-04:** Un registro inactivo no se puede reactivar por la API (el `PUT` no trae el campo activo); se hace por la BD. Un nombre que ya existe como inactivo también da 409.
- **RN-04-05:** No se valida aquí que un registro dado de baja siga referenciado por órdenes, entregas o personal; esas specs (06 a 09) rechazan asignar catálogos inactivos (CLAUDE.md §5.4).

## Contrato de la API
Mismo patrón para los seis recursos (`{recurso}`):

| Método | Ruta | Entrada | Respuesta OK | Errores |
|---|---|---|---|---|
| GET | `/{recurso}` | — | 200 lista de DTO (solo activos) | 500 |
| GET | `/{recurso}/{id}` | — | 200 DTO | 400 id no numérico · 404 |
| POST | `/{recurso}` | JSON | 201 `MensajeResponse` con el DTO creado | 400 · 409 |
| PUT | `/{recurso}/{id}` | JSON | 200 `MensajeResponse` con el DTO actualizado | 400 · 404 · 409 |
| DELETE | `/{recurso}/{id}` | — | 204 | 404 · 409 (solo estatus de pago y disponibilidades) |

| Recurso | Ruta | Entrada | Salida |
|---|---|---|---|
| Sucursales | `/sucursales` | POST `{nombre, prefijoFolio}` · PUT `{nombre}` | `{idSucursal, nombre, prefijoFolio, folioUltimo}` |
| Métodos de pago | `/metodos-pago` | `{tipo}` | `{idMetodo, tipo}` |
| Medios de contacto | `/medios-contacto` | `{nombre}` | `{idMedioContacto, nombre}` |
| Estatus de pago | `/estatus-pago` | `{nombre}` | `{idEstatusPago, nombre}` |
| Disponibilidades | `/disponibilidades` | `{nombre}` | `{idDisponibilidad, nombre}` |
| Roles | `/roles` | `{nombreRol}` | `{idRol, nombreRol}` |

## Criterios de aceptación
**Local** *(perfil `local`, BD en la nube; las pruebas usan nombres `ZZ-prueba-…` y se limpian al final)*
- **CA-04-01:** Dado un entorno sin variables, cuando se ejecuta `./mvnw -q verify`, entonces termina sin errores (las 18 pruebas anteriores siguen pasando).
- **CA-04-02:** Dados los datos del script, entonces cada listado devuelve 200 con sus registros activos: 2 sucursales (`TX`, `PL`), 4 métodos de pago, 4 medios de contacto, 3 estatus de pago, 3 disponibilidades y 3 roles.
- **CA-04-03:** Dado un id existente, `GET /{id}` devuelve 200 con el DTO; con un id inexistente devuelve 404 y el mensaje de la regla; con `abc` devuelve 400.
- **CA-04-04:** Dado un cuerpo válido, `POST` devuelve 201 con el id nuevo en `datos` y el registro aparece en el listado.
- **CA-04-05:** Dado un cuerpo inválido (nombre vacío, nombre más largo que la columna, `prefijoFolio` en minúsculas o de 3 letras, JSON mal formado), `POST` devuelve 400 con `errores` en el formato `El campo <campo> <mensaje>`.
- **CA-04-06:** Dado un nombre que ya existe, `POST` devuelve 409 y el `error` es una sola línea, sin la fila del driver.
- **CA-04-07:** Dado un registro existente, `PUT` devuelve 200 y el cambio se ve en `GET`; con id inexistente devuelve 404; con el nombre de otro registro devuelve 409. Tras un `PUT` de una sucursal, su `folioUltimo` y su `prefijoFolio` quedan **iguales**.
- **CA-04-08:** Dado un registro activo de los cuatro catálogos con borrado lógico, `DELETE` devuelve 204; después `GET /{id}` devuelve 404, ya no sale en el listado y un segundo `DELETE` devuelve 404.
- **CA-04-09:** Dada una fila de prueba de estatus de pago (o disponibilidad) sin uso, `DELETE` devuelve 204 y la fila desaparece. Dada una en uso (`Pagado`), `DELETE` devuelve 409 y la fila sigue.
- **CA-04-10:** Dado Swagger, entonces aparecen las 6 etiquetas con sus 5 operaciones cada una, con sus códigos de respuesta y ejemplos; ningún controller importa un repositorio ni una entidad (`git grep`).
- **CA-04-11:** Dada la BD tras las pruebas, entonces solo quedan los registros originales del script (las filas `ZZ-prueba-…` se eliminan).

**Docker**
- **CA-04-12:** Dada la imagen, `docker run --env-file .env` responde `UP` y un `GET /api/v1/gestik/sucursales` devuelve las 2 sucursales.

**Render** *(después del merge)*
- **CA-04-13:** Dada la URL pública, entonces `GET /api/v1/gestik/sucursales` devuelve las 2 sucursales y un ciclo `POST` → `GET` → `DELETE` de una fila de prueba funciona; Swagger muestra los 6 grupos.

## Fuera de alcance
- Reactivar registros desde la API, paginación y búsqueda por nombre.
- Pruebas unitarias de estos CRUD (CLAUDE.md §9 las pide solo en las specs 08, 09 y 10; si las quieren, se preguntan aparte).
- Categorías de producto y productos (spec 05) y todo lo que las tablas hijas necesiten.
- Seguridad por rol (spec 11).

## Supuestos y preguntas abiertas
- **S1 — Sin borrado lógico en dos catálogos.** `estatus_pago` y `disponibilidad_soporte` no tienen columna de activo y el esquema solo se cambia con permiso (CLAUDE.md §2.5). Se propone **no tocar la BD**: su `DELETE` borra la fila y la FK impide borrar las que están en uso (409). Alternativa: agregar `activo` a las dos tablas con un cambio al script y a la BD en la nube. ****Decidido (usuario): sin tocar la BD, borrado físico con 409 si está en uso.**
- **S2 — Dos DTO en sucursales.** El prefijo es obligatorio en la BD y no cambia nunca, así que `POST` lleva `CreateSucursalDTO {nombre, prefijoFolio}` y `PUT` lleva `UpdateSucursalDTO {nombre}`. Es la única excepción al DTO único `CreateOrUpdate…`.
- **S3 — Los tres estatus de pago tienen significado.** El cálculo de anticipo (specs 08 y 09, y el DML del script) se basa en `Pagado`, `Anticipo` y `Sin pagar`. Renombrarlos o borrarlos desde la API puede romper esa lógica. No se bloquea (el pedido es CRUD completo); se advierte en la descripción de Swagger.
- **S4 — Filas de prueba.** Las pruebas de verificación hacen `INSERT`, `UPDATE` y `DELETE` reales en la BD en la nube con nombres `ZZ-prueba-…`. Para dejar la BD limpia, los registros que quedan inactivos se eliminan al final con un `DELETE` por ese prefijo de nombre. **Tu aprobación cubre esas escrituras y esa limpieza.**
- **S5 — Pruebas de contexto.** Al haber servicios, `GestikApplicationTests` (perfil `test`, sin JPA) necesita simular los seis repositorios con `@MockitoBean`. Cada spec siguiente agrega los suyos a esa lista.

# 2. Plan

## Archivos a crear
Por catálogo, en `com.ipn.mx.catalogo.<modulo>` (`sucursal`, `metodopago`, `mediocontacto`, `estatuspago`, `disponibilidad`, `rol`):

| Capa | Clases |
|---|---|
| `domain` | entidad (`Sucursal`, `MetodoPago`, `MedioContacto`, `EstatusPago`, `Disponibilidad`, `Rol`) |
| `repository` | `XRepository extends JpaRepository<X, Integer>` con `findByActivo…True()` (en los cuatro con borrado lógico) |
| `dto` | `XDTO` (salida) y `CreateOrUpdateXDTO` (entrada); en sucursales, `CreateSucursalDTO` y `UpdateSucursalDTO` |
| `mapper` | `XMapper` final con métodos estáticos `convertirADTO`, `convertirAEntity`, `actualizarAPartirDeDTO`, `convertirAListaDTO`, todos tolerantes a `null` |
| `service` | `XService` e `impl/XServiceImpl` con `findAll`, `findById`, `save`, `update`, `delete` |
| `controller` | `XController` con `readAll`, `read`, `create`, `update`, `delete` y Swagger |

Se modifica `GestikApplicationTests` (los 6 repositorios simulados). Sin cambios en `pom.xml`, `application.properties` ni la BD.

## Modelo
| Entidad (tabla) | Atributos y columnas |
|---|---|
| `Sucursal` (`sucursales`) | `idSucursal` (`id_sucursal`, IDENTITY), `nombre` (120), `prefijoFolio` (`prefijo_folio`, 2, `updatable = false`), **`folioUltimo` (`folio_ultimo`, `insertable = false, updatable = false`)**, `activoSucursal` |
| `MetodoPago` (`metodo_pago`) | `idMetodo`, `tipo` (50), `activoMetodo` |
| `MedioContacto` (`medio_contacto`) | `idMedioContacto`, `nombre` (50), `activo` |
| `EstatusPago` (`estatus_pago`) | `idEstatusPago`, `nombre` (30) |
| `Disponibilidad` (`disponibilidad_soporte`) | `idDisponibilidad`, `nombre` (30) |
| `Rol` (`roles`) | `idRol`, `nombreRol` (`nombre_rol`, 50), `activoRol` |

Todas con `@Column(name, nullable, length, unique)`, Lombok `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder` (nunca `@Data`) y `Serializable`. `folio_ultimo` va marcada como columna de solo lectura: si no, Hibernate pisaría el contador del trigger en cada `UPDATE` de la sucursal.

## Lógica del servicio
- `findAll`: repositorio `findByActivo…True()` → `convertirAListaDTO` (`@Transactional(readOnly = true)`).
- `findById`: método privado `buscarActivo(id)`: `findById(id).filter(activo).orElseThrow(() -> new EntityNotFoundException("La sucursal " + id + " no existe"))`.
- `save`: `convertirAEntity` (con `activo = true` en los que lo tienen) → `saveAndFlush` (para que el `UNIQUE` falle aquí y no al confirmar) → DTO. El controller envuelve en `MensajeResponse` con 201.
- `update`: `buscarActivo` → `actualizarAPartirDeDTO` → `saveAndFlush` → DTO.
- `delete`: `buscarActivo` → `activo = false` (cuatro catálogos) o `repository.delete` + `flush` (estatus de pago y disponibilidad; una FK violada sube como `DataIntegrityViolationException` → 409 por el handler global).
- Los textos de mensajes en español con género correcto («La sucursal», «El método de pago», «El medio de contacto», «El estatus de pago», «La disponibilidad», «El rol»).

## Decisiones técnicas (y alternativas descartadas)
- **Seis módulos casi iguales, sin clase base genérica.** CLAUDE.md pide Swagger explícito por endpoint y mapeo por módulo; una clase genérica ahorraría líneas pero complicaría la documentación y las specs siguientes. Se acepta la repetición.
- **`saveAndFlush` en vez de `save`:** el 409 por nombre repetido sale dentro del método del servicio y no en el commit.
- **Chequeo previo de nombre repetido (descartado):** la restricción `UNIQUE` ya lo resuelve y el handler da el 409; dos consultas serían más código y una condición de carrera.
- **Rutas:** `/sucursales`, `/metodos-pago`, `/medios-contacto`, `/estatus-pago`, `/disponibilidades`, `/roles`.

## Riesgos
- **Hibernate pisando `folio_ultimo`:** se evita con las columnas de solo lectura; CA-04-07 lo comprueba.
- **YugabyteDB y las secuencias en bloques de 100:** los ids nuevos pueden saltar (por ejemplo, de 4 a 101). Es normal, no un error.
- **Datos del script modificados por las pruebas:** las pruebas solo tocan filas `ZZ-prueba-…`; los `DELETE` sobre filas en uso fallan por FK y no cambian nada.
- **Contexto de pruebas:** si un `@MockitoBean` falta, `GestikApplicationTests` falla con «no bean of type XRepository»; se detecta en `verify`.

# 3. Tareas
Un commit por tarea; antes de cada commit, `./mvnw -q verify`. Sin `Co-Authored-By`. Rama `spec/04-catalogos`; al final, push de la rama y Pull Request a `main`.

- [x] T01 Sucursales (entidad, repositorio, DTO, mapper, servicio, controller con Swagger) y los 6 `@MockitoBean` en `GestikApplicationTests` (RF-04-01…05, RF-04-07…10, RN-04-01…03) → `feat(sucursal): CRUD de sucursales con borrado lógico [spec-04]`
- [x] T02 Métodos de pago → `feat(metodopago): CRUD de métodos de pago con borrado lógico [spec-04]`
- [x] T03 Medios de contacto → `feat(mediocontacto): CRUD de medios de contacto con borrado lógico [spec-04]`
- [x] T04 Estatus de pago, con borrado físico y 409 si está en uso (RF-04-06) → `feat(estatuspago): CRUD de estatus de pago [spec-04]`
- [x] T05 Disponibilidades de soporte, igual que T04 → `feat(disponibilidad): CRUD de disponibilidades de soporte [spec-04]`
- [x] T06 Roles → `feat(rol): CRUD de roles con borrado lógico [spec-04]`
- [x] T07 Verificar CA-04-01…11 con `curl` en local contra la BD en la nube, limpiar las filas `ZZ-prueba-…` y registrar resultados abajo
- [x] T08 Verificación Docker (CA-04-12) → `docs(spec): verificación local y Docker de los catálogos [spec-04]`
- [x] T09 Push de la rama y Pull Request a `main`; **pedir confirmación** antes de mergear (Render despliega desde `main`); borrar la rama
- [x] T10 Verificar CA-04-13 en la URL pública, estado `Verificada` y actualizar `ROADMAP.md` (rama corta + PR) → `docs(spec): verificación de los catálogos en Render [spec-04]`

## Resultado de la verificación
| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-04-01 | OK | `./mvnw -q verify` sin variables ni BD → exit 0; 18 pruebas siguen pasando (el contexto simula `EntityManager` y los 6 repositorios) |
| CA-04-02 | OK | `GET` de los 6 recursos → 200 con 2 sucursales (`TX` folioUltimo 4, `PL` 2), 4 métodos de pago, 4 medios de contacto, 3 estatus de pago, 3 disponibilidades y 3 roles |
| CA-04-03 | OK | `GET /sucursales/1` → 200; `/sucursales/9999` → 404 «La sucursal 9999 no existe»; `/roles/9999` → 404 «El rol 9999 no existe»; `/sucursales/abc` → 400 «El parámetro 'id' tiene un valor inválido» |
| CA-04-04 | OK | `POST` de los 6 recursos con `ZZ-prueba-…` → 201 `{"mensaje":"Sucursal creada correctamente","datos":{"idSucursal":101,…,"folioUltimo":0}}`; los ids empiezan en 101 por el bloque de la secuencia de Yugabyte; las filas aparecen en el listado |
| CA-04-05 | OK | `400` con `errores`: «El campo nombre no puede estar vacío», «El campo prefijoFolio debe tener exactamente 2 letras mayúsculas» (con `zz` y con `ABC`), «El campo nombre no puede tener más de 120 caracteres», «El campo tipo no puede estar vacío» (solo espacios), «El campo nombre no puede tener más de 30 caracteres» (estatus de pago); JSON mal formado → 400 |
| CA-04-06 | OK | Nombre repetido en sucursales, métodos de pago y roles → `409` con `error: "ERROR: duplicate key value violates unique constraint \"sucursales_nombre_key\""`, una sola línea; prefijo repetido → `409` por `sucursales_prefijo_folio_key` |
| CA-04-07 | OK | `PUT /sucursales/101` → 200 y `GET` muestra el cambio; id 9999 → 404; nombre de otra sucursal → 409; rol con espacios `"  ZZ-prueba-rol-2  "` → guardado sin espacios; estatus de pago con el nombre `Pagado` → 409; método de pago vacío → 400. SQL real del `UPDATE` (con `show-sql`): `update sucursales set activo_sucursal=?,nombre=? where id_sucursal=?` → no incluye `folio_ultimo` ni `prefijo_folio`; TX y PL conservan folioUltimo 4 y 2 al final |
| CA-04-08 | OK | Sucursales, métodos de pago, medios de contacto y roles: `DELETE` → 204, `GET` posterior → 404, `DELETE` repetido → 404, 0 filas `ZZ-prueba` en el listado |
| CA-04-09 | OK | Estatus de pago y disponibilidad de prueba sin uso: `DELETE` → 204 y `GET` → 404. En uso: `DELETE /estatus-pago/1` → 409 (`orden_servicio_id_estatus_pago_fkey`), `DELETE /disponibilidades/1` → 409 (`orden_servicio_id_disponibilidad_fkey`); ambas filas siguen con `GET` 200 |
| CA-04-10 | OK | `/v3/api-docs`: 6 etiquetas de catálogo con 5 operaciones cada una (+1 de Notificaciones = 31), todas con resumen y respuestas (p. ej. estatus de pago `DELETE`: 204, 400, 404, 409, 500); `CreateSucursalDTO` trae ejemplos, `maxLength` y `pattern`. `grep` en controllers: ninguno importa repositorio ni entidad; 0 `try`, `@Data`, `@Autowired`, `System.out` ni `TODO` en `catalogo/` |
| CA-04-11 | OK | Tras las pruebas quedaban 4 filas `ZZ-prueba-…` inactivas (sucursal, método de pago, medio de contacto, rol, todas id 101). Se listaron y se borraron con `DELETE … WHERE nombre LIKE 'ZZ-prueba-%' AND activo = FALSE` en una transacción. Conteos finales: 2, 4, 4, 3, 3, 3; folios TX=4 y PL=2 sin cambio |
| CA-04-12 | OK | `docker build -t gestik .` (BUILD_EXIT=0, imagen creada 17:16 UTC, comprobada) y `docker run --env-file .env -p 8081:8080 gestik` → health `UP`, `GET /api/v1/gestik/sucursales` → 200 con las 2 sucursales, `/v3/api-docs` con 13 rutas, 0 `ERROR` en el log |
| CA-04-13 | OK | Tras el merge de la PR #1 (`2a2c41a`) Render desplegó en ~50 s. En `https://gestik-backend.onrender.com`: `GET /api/v1/gestik/sucursales` → 200 con TX (folioUltimo 4) y PL (2); los otros 5 listados → 200 con 4, 4, 3, 3 y 3 registros ordenados por id; `/v3/api-docs` lista 6 grupos de 5 operaciones (+1 de Notificaciones = 31) y `servers[0]` es la URL de Render; Swagger UI 200. Ciclo con una disponibilidad de prueba: `POST` → 201 (id 201), `GET` → 200, `POST` repetido → 409, `DELETE` → 204, `GET` → 404; la lista volvió a 3 filas, sin residuos |

## Observaciones
- **Boot 4 y `EntityManager`:** `SucursalServiceImpl` recibe el `EntityManager` por constructor (para `refresh` tras el insert y leer `folio_ultimo`). Funciona en la app real; en el perfil `test` (sin JPA) se simula con `@MockitoBean`.
- **409 y nombres internos:** el `error` del 409 es la primera línea del driver, que incluye el nombre de la restricción o de la FK (por ejemplo `orden_servicio_id_estatus_pago_fkey`). No trae datos de filas, pero sí nombres del esquema. Es el diseño de la spec 02.
- **Ejemplos de Swagger:** los ejemplos válidos crean filas reales al probarlos en la URL pública (por ejemplo la sucursal `ZZ`); una segunda ejecución da 409 por nombre repetido.
- **Orden de los listados (revisión de la PR):** `findAll` y `findByActivo…True` no tenían `ORDER BY`, así que el orden no estaba garantizado. Ahora los seis listados ordenan por su id (`Sort.by("idX")`). Se comprobó el SQL con `show-sql` (`… order by x1_0.id_…`) y que los 6 `GET` responden 200 con los mismos registros.
- **Generación:** los seis módulos salieron de una plantilla para que fueran idénticos; el código es el de cada commit, sin dependencia del generador.
- **Render:** se usó una disponibilidad para el ciclo porque su borrado es físico y no deja filas inactivas. El borrado lógico de los otros cuatro catálogos se verificó en local (CA-04-08).
- **Flujo de Git:** la PR #1 se creó y mergeó desde GitHub porque el token no tenía permiso de Pull requests; ya se corrigió.
