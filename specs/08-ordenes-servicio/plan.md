# Plan 08 — Órdenes de servicio

## Archivos a crear / modificar
| Paquete (`com.ipn.mx`) | Clases |
|---|---|
| `ordenservicio` | `domain/{OrdenServicio, OrdenServicioPantalla, OrdenServicioMaterial, OrdenServicioSoporte}`, `repository/OrdenServicioRepository`, `dto/{OrdenServicioDTO, PantallaDTO, MaterialDTO, SoporteDTO, TecnicoDTO, CreateOrUpdateOrdenServicioDTO, CreateOrUpdatePantallaDTO, CreateOrUpdateMaterialDTO, CreateOrUpdateSoporteDTO, AsignarTecnicosDTO}`, `mapper/OrdenServicioMapper`, `service/OrdenServicioService` e `impl`, `controller/OrdenServicioController` |
| `notificacion` | `event/{OrdenServicioCreadaEvent, TecnicosAsignadosEvent}`; dos métodos nuevos en `NotificacionListener` |

Se modifican `application.properties` (`spring.jpa.properties.hibernate.default_batch_fetch_size=50`) y `GestikApplicationTests` (un `@MockitoBean`). Pruebas nuevas: `OrdenServicioServiceImplTest` y `NotificacionListenerTest`. Sin cambios de esquema ni dependencias nuevas.

## Modelo: entidades y mapeo JPA
| Entidad (tabla) | Notas |
|---|---|
| `OrdenServicio` (`orden_servicio`) | `folio`, `fechaCreacion`, `subtotal`, `iva`, `total`, `saldo` con `insertable = false, updatable = false`. `@ManyToOne` LAZY a cliente, dirección, medio de contacto, empleado, estatus, método y disponibilidad (opcional). `activoOrden` |
| Hijas | `total` solo lectura; `@ManyToOne` LAZY a la orden; material además `producto` opcional. En la orden: `@OneToMany(mappedBy = "orden", cascade = ALL, orphanRemoval = true)` + `@OrderBy` por id |
| `tecnicos` | `Set<Empleado>` con `@ManyToMany` + `@JoinTable(asignar_tecnico)` |

## DTOs y validaciones
- Reglas de RF-08-07 con `jakarta.validation`; listas `List<@NotNull @Valid …>`.
- El constructor compacto limpia textos y convierte en 0 / lista vacía lo omitido (`anticipo`, importes de pantalla, listas).
- `AsignarTecnicosDTO(@NotNull List<@NotNull Integer> idEmpleados)`: la lista vacía es válida, omitirla no.
- `@Schema` de la hora como `type = "string", example = "10:00"`.

## Lógica del servicio
- **Crear:** validar fecha ≥ `LocalDate.now()` → resolver referencias activas (cliente; dirección con `findByIdDireccionAndClienteIdCliente` y activa; empleado con sucursal; catálogos; productos) → armar orden e hijos → `saveAndFlush` → `entityManager.refresh` (la cascada también refresca los hijos) → si `anticipo > total`, `ReglaNegocioException` (deshace todo, incluido el contador de folio) → publicar `OrdenServicioCreadaEvent` → DTO.
- **Actualizar:** `buscarActiva` → mismas referencias → si cambia el responsable, el `prefijoFolio` de su sucursal debe ser el inicio del folio (RN-08-05) → `clear()` + `addAll()` en las tres listas → flush, refresh y revisión del anticipo.
- **Asignar técnicos:** `buscarActiva` → ids sin repetir, cada empleado activo → reemplazar el `Set` → `saveAndFlush` → si la lista no queda vacía, publicar `TecnicosAsignadosEvent`.
- **Eliminar:** `activoOrden = false`.
- **Eventos:** `record` con textos ya resueltos (correos, folio, fecha, hora, dirección, total / cliente, teléfono, observaciones); el listener no toca entidades LAZY.
- **Listener:** arma el texto, usa `PlantillaCorreo.base` y llama a `EmailService` una vez por destinatario; sin correo → `log.info` y se omite.

## Decisiones técnicas (y alternativas descartadas)
- **Lotes (`default_batch_fetch_size`) y `@EntityGraph` solo en las relaciones `@ManyToOne`:** traer las listas con un solo `JOIN FETCH` falla (`MultipleBagFetchException`) o multiplica filas.
- **Sucursal de origen = prefijo del folio:** no se agrega columna.
- **Anticipo validado después del `refresh`:** el total solo lo calcula la BD; repetir la fórmula en Java se descarta.

## Riesgos
- Dos altas simultáneas en la misma sucursal compiten por `folio_ultimo`; Yugabyte puede abortar una (500). Con el tráfico del avance se acepta, sin reintentos.
- Un importe enorme desborda `NUMERIC` en la BD y responde 409.
- `POST /ordenes-servicio` sigue abierto hasta la spec 11 y envía correo al cliente registrado.

## Verificación
| CA | Cómo |
|---|---|
| 01 | `./mvnw -q verify` |
| 02–07, 09 | Script de peticiones HTTP contra el perfil `local`; `folio_ultimo` y huérfanos con `psql` |
| 08 | Cliente y empleado de prueba con correo real; bandeja y log |
| 10 | `docker build`, `docker run --env-file .env` |
| 11 | Peticiones a Render tras el merge |

Las órdenes de prueba se borran con `psql` (se pide confirmación) y **los folios que consumen no se recuperan**.
