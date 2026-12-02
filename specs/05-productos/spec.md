# Spec 05 ⚡ — Productos y categorías (CRUD)
**Estado:** Verificada · **Modo:** rápido (spec, plan y tareas en este archivo, una sola aprobación) · **Rúbrica:** Lógica de negocio con CRUD de todas las entidades (15), Swagger UI (10) · **Depende de:** Specs 01, 02 y 04 (mismo patrón de capas)

# 1. Spec

## Objetivo
Exponer el CRUD de las categorías de producto y del catálogo de productos (soportes e instalaciones, con su precio). Las órdenes de servicio y las entregas (specs 08 y 09) toman de aquí la descripción y el precio de sus renglones. Incluye el filtro `GET /productos?categoria=`, que alimenta el combo de productos por categoría.

## Historias de usuario
- Como vendedor quiero ver los productos de una categoría con su precio, para armar una entrega o una orden sin escribir el precio a mano.
- Como administrador quiero crear, cambiar de precio, recategorizar y dar de baja productos y categorías, para mantener el catálogo al día.
- Como profesor quiero ver los dos CRUD y el filtro en Swagger con ejemplos que funcionan.

## Requisitos funcionales
- **RF-05-01:** DEBEN existir los cinco endpoints (listar, consultar, crear, actualizar, eliminar) para `categorias-producto` y para `productos`, bajo `/api/v1/gestik`.
- **RF-05-02:** Los listados DEBEN devolver solo registros activos, ordenados por id. Una lista vacía es `200 []`. `GET /{id}` de un registro inexistente o inactivo responde 404 («La categoría 9 no existe», «El producto 9 no existe»).
- **RF-05-03:** `POST` → 201 con `MensajeResponse` y el registro creado en `datos`; `PUT` → 200 con `MensajeResponse`; `DELETE` → 204 sin cuerpo y **borrado lógico** (`activo_categoria`, `activo_producto` en `false`). Un `DELETE` repetido responde 404.
- **RF-05-04:** `GET /productos?categoria={idCategoria}` DEBE devolver solo los productos activos de esa categoría. Sin el parámetro devuelve todos.
- **RF-05-05:** El producto DEBE salir con su categoría: `{idProducto, nombre, precio, idCategoria, nombreCategoria}`. La entrada es `{nombre, precio, idCategoria}`.
- **RF-05-06:** `precio` DEBE ser mayor que 0, con máximo 2 decimales y cabida en `NUMERIC(10,2)` (hasta 99,999,999.99); se devuelve siempre con 2 decimales (`100` → `100.00`). Nombre de producto máx. 100 caracteres, nombre de categoría máx. 100, ambos obligatorios y sin espacios al inicio ni al final.
- **RF-05-07:** Un nombre repetido (de producto o de categoría, también si el existente está inactivo) DEBE responder 409 con solo la primera línea del mensaje del driver.
- **RF-05-08:** Todos los endpoints DEBEN quedar documentados en Swagger con códigos de respuesta, `@Parameter` en `{id}` y en `categoria`, y ejemplos válidos; con el comentario de la URL de prueba encima de cada uno.

## Reglas de negocio
- **RN-05-01:** Al crear o actualizar un producto, `idCategoria` DEBE apuntar a una categoría **activa**; si no existe o está inactiva, 400 con «La categoría 99 no existe o está inactiva» (CLAUDE.md §5.4, referencias activas).
- **RN-05-02:** Una categoría **no se puede dar de baja mientras tenga productos activos**: 400 «La categoría 'Soportes Fijos' tiene 6 productos activos; muévelos o dalos de baja primero». Una categoría sin productos activos (aunque tenga inactivos) sí se puede dar de baja.
- **RN-05-03:** `GET /productos?categoria=` con una categoría que no existe o está inactiva responde 404 (un id mal escrito no debe parecer «sin productos»); con una categoría válida sin productos responde `200 []`.
- **RN-05-04:** Dar de baja un producto no afecta a las órdenes y entregas que ya lo usan: sus renglones guardan su propia descripción y precio (spec 01).
- **RN-05-05:** Un registro inactivo no se reactiva por la API (el `PUT` no trae el campo activo); se hace por la BD.
- **RN-05-06:** Toda la lógica vive en el servicio; los controllers no tienen `try/catch` ni conocen repositorios ni entidades.

## Contrato de la API
| Método | Ruta | Entrada | Respuesta OK | Errores |
|---|---|---|---|---|
| GET | `/categorias-producto` | — | 200 lista `{idCategoria, nombre}` | 500 |
| GET | `/categorias-producto/{id}` | — | 200 | 400 · 404 |
| POST | `/categorias-producto` | `{nombre}` | 201 `MensajeResponse` | 400 · 409 |
| PUT | `/categorias-producto/{id}` | `{nombre}` | 200 `MensajeResponse` | 400 · 404 · 409 |
| DELETE | `/categorias-producto/{id}` | — | 204 | 400 (tiene productos activos) · 404 |
| GET | `/productos` y `/productos?categoria={id}` | — | 200 lista de producto | 400 (id no numérico) · 404 (categoría inexistente) |
| GET | `/productos/{id}` | — | 200 | 400 · 404 |
| POST | `/productos` | `{nombre, precio, idCategoria}` | 201 `MensajeResponse` | 400 · 409 |
| PUT | `/productos/{id}` | `{nombre, precio, idCategoria}` | 200 `MensajeResponse` | 400 · 404 · 409 |
| DELETE | `/productos/{id}` | — | 204 | 404 |

## Criterios de aceptación
**Local** *(perfil `local`, BD en la nube; las pruebas usan nombres `ZZ-prueba-…` y se limpian al final)*
- **CA-05-01:** Sin variables de entorno ni BD, `./mvnw -q verify` termina sin errores (las 18 pruebas siguen pasando).
- **CA-05-02:** Dados los datos del script, `GET /categorias-producto` devuelve 6 y `GET /productos` devuelve 17, ordenados por id y cada producto con su `nombreCategoria` y su precio con 2 decimales (`NB-X200` → 199.99, `INST. LED 60" a 75"` → 1000.00).
- **CA-05-03:** `GET /productos?categoria=2` devuelve los 6 productos de esa categoría; `?categoria=4` (existe, sin productos) devuelve `200 []`; `?categoria=999` devuelve 404; `?categoria=abc` devuelve 400.
- **CA-05-04:** `GET /productos/1` devuelve 200 con su categoría; `GET /productos/9999` devuelve 404; un producto dado de baja devuelve 404.
- **CA-05-05:** `POST /categorias-producto` válido devuelve 201 con el id; vacía o de más de 100 caracteres, 400; repetida, 409.
- **CA-05-06:** `POST /productos` válido (por ejemplo precio `100`) devuelve 201 con `precio: 100.00` y su `nombreCategoria`. Devuelven 400: precio `0`, negativo, con 3 decimales o mayor al máximo; nombre vacío o de más de 100; `idCategoria` nulo, inexistente o de una categoría inactiva (con el mensaje de RN-05-01). Un nombre repetido devuelve 409 sin la fila del driver.
- **CA-05-07:** `PUT /productos/{id}` cambia precio, nombre y categoría (200, visible en `GET` y en el filtro de la categoría nueva); id inexistente 404; categoría inactiva 400; nombre de otro producto 409.
- **CA-05-08:** `DELETE /productos/{id}` devuelve 204; después `GET` devuelve 404, ya no sale en el listado ni en el filtro, y un segundo `DELETE` devuelve 404.
- **CA-05-09:** `DELETE /categorias-producto/1` (tiene productos activos) devuelve 400 con el mensaje de RN-05-02 y la categoría sigue activa; una categoría de prueba sin productos devuelve 204 y luego 404; una categoría de prueba con un producto ya dado de baja también se puede dar de baja.
- **CA-05-10:** Swagger muestra las etiquetas «Categorías de producto» y «Productos» con 5 operaciones cada una, el parámetro `categoria` documentado, y ejemplos y códigos de respuesta; ningún controller importa repositorios ni entidades (`git grep`).
- **CA-05-11:** Tras las pruebas solo quedan los datos del script: 6 categorías y 17 productos (las filas `ZZ-prueba-…` se eliminan).

**Docker**
- **CA-05-12:** `docker run --env-file .env` responde `UP` y `GET /api/v1/gestik/productos?categoria=2` devuelve 6 productos.

**Render** *(después del merge)*
- **CA-05-13:** En la URL pública, `GET /productos?categoria=2` devuelve 6 productos, Swagger muestra los dos grupos nuevos y un ciclo `POST` → `GET` → `DELETE` de un producto de prueba funciona.

## Fuera de alcance
- Paginación, búsqueda por nombre o por rango de precio, reactivar registros, historial de precios.
- Pruebas unitarias nuevas (CLAUDE.md §9 las pide en las specs 08, 09 y 10).
- Seguridad por rol (spec 11).

## Supuestos y preguntas abiertas
- **S1 — Filtro por id.** `?categoria=` recibe el **id** de la categoría, no su nombre (los nombres tienen espacios y mayúsculas). Si prefieren filtrar por nombre, se cambia sin afectar al resto.
- **S2 — Baja de categoría bloqueada.** En vez de dar de baja en cascada los productos, se bloquea (RN-05-02): es más seguro, porque un producto activo de una categoría inactiva no saldría en ningún filtro. Alternativa descartada: baja en cascada.
- **S3 — Categoría con id inexistente en el filtro.** Responde 404 y no `200 []` (RN-05-03), para detectar errores de captura. Una lista vacía sigue siendo `200 []` cuando la categoría es válida.
- **S4 — Estructura de paquetes.** Siguiendo CLAUDE.md §4.1, ambas entidades viven en `com.ipn.mx.producto` (`controller`, `domain`, `dto`, `mapper`, `repository`, `service`), no en un paquete por entidad como en los catálogos.
- **S5 — Filas de prueba.** Las pruebas hacen `INSERT`, `UPDATE` y `DELETE` reales en la BD en la nube con nombres `ZZ-prueba-…`; los registros que queden inactivos se borran al final con un `DELETE` por ese prefijo (primero productos y luego categorías, por la FK). **Tu aprobación cubre esas escrituras y esa limpieza**, igual que en la spec 04.
- **S6 — Endpoints abiertos.** Hasta la spec 11 cualquiera con la URL puede crear, cambiar de precio o dar de baja productos. El borrado es lógico y reversible solo por la BD.

# 2. Plan

## Archivos a crear
Todo en `com.ipn.mx.producto` (S4):

| Capa | Clases |
|---|---|
| `domain` | `CategoriaProducto`, `Producto` |
| `repository` | `CategoriaProductoRepository`, `ProductoRepository` |
| `dto` | `CategoriaProductoDTO`, `CreateOrUpdateCategoriaProductoDTO`, `ProductoDTO`, `CreateOrUpdateProductoDTO` |
| `mapper` | `CategoriaProductoMapper`, `ProductoMapper` (métodos estáticos y tolerantes a `null`) |
| `service` e `impl` | `CategoriaProductoService(Impl)`, `ProductoService(Impl)` |
| `controller` | `CategoriaProductoController`, `ProductoController` |

Se modifica `GestikApplicationTests` (se simulan los dos repositorios nuevos). Sin cambios en `pom.xml`, `application.properties` ni BD.

## Modelo
| Entidad (tabla) | Atributos y columnas |
|---|---|
| `CategoriaProducto` (`categoria_producto`) | `idCategoria` (`id_categoria`, IDENTITY), `nombre` (100, único), `activoCategoria` (`activo_categoria`) |
| `Producto` (`productos`) | `idProducto`, `nombre` (100, único), `precio` (`NUMERIC(10,2)`, `BigDecimal`, `precision = 10, scale = 2`), `activoProducto`, `categoria` (`@ManyToOne(fetch = LAZY)`, `@JoinColumn(name = "id_categoria", nullable = false)`) |

Lombok `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder`; nunca `@Data`. `Serializable`.

## DTOs y validaciones
- `CreateOrUpdateCategoriaProductoDTO(nombre)`: `@NotBlank`, `@Size(max = 100)`.
- `CreateOrUpdateProductoDTO(nombre, precio, idCategoria)`: nombre igual que arriba; `precio`: `@NotNull`, `@DecimalMin(value = "0.01")`, `@Digits(integer = 8, fraction = 2)`; `idCategoria`: `@NotNull`. Mensajes en español y `@Schema` con ejemplos válidos.
- Salida de producto: `ProductoDTO(idProducto, nombre, precio, idCategoria, nombreCategoria)`.

## Lógica del servicio
- **Categoría:** igual que los catálogos de la spec 04 (`buscarActivo`, `saveAndFlush`, borrado lógico) y, en `delete`, antes de dar de baja cuenta `productoRepository.countByCategoriaAndActivoProductoTrue(categoria)`; si es mayor que 0 lanza `ReglaNegocioException` (RN-05-02).
- **Producto:**
  - `findAll(Integer categoria)`: si `categoria == null`, `findByActivoProductoTrue(Sort)`; si no, valida la categoría con `buscarCategoriaActiva` (404 si no existe) y llama a `findByCategoriaIdCategoriaAndActivoProductoTrue(id, Sort)`. Las dos consultas llevan `@EntityGraph(attributePaths = "categoria")` para no hacer una consulta por producto (`open-in-view=false`).
  - `save` y `update`: resuelven la categoría con `categoriaRepository.findById(id).filter(activa).orElseThrow(() -> new ReglaNegocioException(...))` (RN-05-01) y después `saveAndFlush`.
  - `delete`: `buscarActivo` y `activoProducto = false`.
- **Mapper:** `precio.setScale(2)` al convertir, para devolver siempre dos decimales; el DTO de entrada ya garantiza que no hay más de 2.
- Mensajes con género correcto («La categoría», «El producto»).

## Decisiones técnicas (y alternativas descartadas)
- **Se reutiliza el patrón de la spec 04** (estructura, `saveAndFlush`, `Sort.by(id)`, mensajes del handler global); no se crea una clase base genérica.
- **`@EntityGraph` en vez de `JOIN FETCH` manual:** menos código y cubre el `Sort`.
- **El filtro `categoria` es un parámetro opcional del mismo `GET /productos`**, no una ruta aparte.
- **Dos entidades en un mismo paquete (S4)** para respetar el árbol de CLAUDE.md §4.1.

## Riesgos
- **LazyInitializationException:** el DTO usa `categoria.nombre`; se mapea dentro de la transacción del servicio y las consultas traen la categoría con `@EntityGraph`. CA-05-02 y CA-05-07 lo comprueban.
- **Dos servicios acoplados:** `CategoriaProductoServiceImpl` usa `ProductoRepository` para la regla RN-05-02 (dependencia en un solo sentido; no hay ciclo).
- **Precios con decimales raros en JSON** (`1e2`, `100.999`): `@Digits` los rechaza con 400.
- **Contexto de pruebas:** si falta un `@MockitoBean`, `GestikApplicationTests` falla con «no bean of type …Repository»; se ve en `verify`.

# 3. Tareas
Un commit por tarea; antes de cada commit, `./mvnw -q verify`. Sin `Co-Authored-By`. Rama `spec/05-productos`; al final, push de la rama y Pull Request a `main`.

- [x] T01 Entidades `CategoriaProducto` y `Producto` y sus repositorios (con `@EntityGraph`), y los dos `@MockitoBean` nuevos (RF-05-05, RF-05-06) → `feat(producto): entidades y repositorios de productos y categorías [spec-05]`
- [x] T02 CRUD de categorías de producto con la regla de baja (RF-05-01…03, RF-05-07, RF-05-08, RN-05-02) → `feat(producto): CRUD de categorías de producto con borrado lógico [spec-05]`
- [x] T03 CRUD de productos con el filtro `?categoria=` y las reglas de categoría activa (RF-05-01…08, RN-05-01, RN-05-03) → `feat(producto): CRUD de productos con filtro por categoría [spec-05]`
- [x] T04 Verificar CA-05-01…11 con `curl` en local contra la BD en la nube, limpiar las filas `ZZ-prueba-…` y registrar resultados
- [x] T05 Verificación Docker (CA-05-12) → `docs(spec): verificación local y Docker de los productos [spec-05]`
- [x] T06 Push de la rama y Pull Request a `main`; **pedir confirmación** antes de mergear (Render despliega desde `main`)
- [x] T07 Verificar CA-05-13 en la URL pública, estado `Verificada` y actualizar `ROADMAP.md` (rama corta + PR) → `docs(spec): verificación de los productos en Render [spec-05]`

## Resultado de la verificación
| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-05-01 | OK | `./mvnw -q verify` → exit 0, 19 pruebas (la de `EjemplosErrorCustomizer` suma una a las 18 previstas) |
| CA-05-02 | OK | `GET /categorias-producto` → 6; `GET /productos` → 17 ordenados 1…17; id 1 = `{"precio":199.99,"nombreCategoria":"Soportes Movibles"}`, id 17 con `1000.00` |
| CA-05-03 | OK | `?categoria=2` → 200, 6 productos, todos de la categoría 2; `=4` → `200 []`; `=999` → 404 «La categoría 999 no existe»; `=abc` → 400 |
| CA-05-04 | OK | `/productos/1` → 200; `/9999` → 404 «El producto 9999 no existe»; `/abc` → 400; producto dado de baja → 404 (ver CA-05-08) |
| CA-05-05 | OK | POST con `"  ZZ-prueba-catA  "` → 201, nombre sin espacios (id 101); `""` → 400; 101 caracteres → 400; repetida (propia y «Soportes Fijos») → 409 |
| CA-05-06 | OK | precio `100` → 201 con `100.00` y `nombreCategoria`; 10 casos inválidos (precio 0, −5, 1.234, 100000000, `"abc"`, sin precio; nombre vacío o de 101; sin `idCategoria`; categoría 9999) → todos 400; categoría inactiva → 400; nombre repetido (propio y `NB-X200`) → 409 |
| CA-05-07 | OK | PUT cambia nombre, precio (`250.50`) y categoría; visible en `GET` y en el filtro de la nueva (vacío en la anterior); `/9999` → 404; categoría inactiva → 400; nombre de otro producto → 409 |
| CA-05-08 | OK | `DELETE` → 204; `GET` → 404; fuera de listado y de filtro; segundo `DELETE` → 404 |
| CA-05-09 | OK | `DELETE /categorias-producto/1` → 400 «La categoría 'Soportes Fijos' tiene 6 productos activos; muévelos o dalos de baja primero» y sigue activa; categoría de prueba con producto → 400; con solo un producto inactivo y vacía → 204 y luego 404 |
| CA-05-10 | OK | `/v3/api-docs`: «Productos» 5 operaciones, «Categorías de producto» 5; parámetro `categoria` con descripción y ejemplo; GET con 200/400/404/500; los errores de ambos grupos con ejemplo propio |
| CA-05-11 | OK | `psql`: borradas 1 fila de `productos` y 3 de `categoria_producto` (`ZZ-prueba-…`); quedan 17 productos y 6 categorías, 0 filas `ZZ` |
| CA-05-12 | OK | `docker build` → `BUILD_EXIT=0`; contenedor en :8081 con `.env`: `/actuator/health` → UP, `?categoria=2` → 6 productos (todos de la categoría 2), `/productos/1` y `/categorias-producto` → 200. El primer arranque del contenedor terminó con código 1 sin dejar log (lo borré al limpiar); el segundo arrancó en 17 s sin cambios |
| CA-05-13 | OK | Render, tras el merge de #3 y #4: health UP; `?categoria=2` → 6 productos; 17 productos / 6 categorías; `?categoria=999` → 404, `=abc` → 400; ciclo `POST` (id 201, `100.00`, «Paquete soporte») → `GET` 200 → `DELETE` 204 → `GET` 404; fila de prueba borrada con `psql`. Swagger: «Productos» y «Categorías de producto» con 5 operaciones; 118 errores documentados, todos con ejemplo propio |

## Observaciones

- El auto-deploy de Render no se disparó con los merges de las PR #2, #3 y #4 hasta que se hizo un deploy manual; conviene confirmar en Render que Auto-Deploy esté en «On Commit» sobre `main`.
- Los merges de #3 y #4 se desplegaron juntos, por eso CA-05-13 también confirma el arreglo de los ejemplos de error de Swagger (PR #3).
