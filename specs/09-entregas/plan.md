# Plan 09 — Entregas

## Archivos a crear / modificar
| Paquete (`com.ipn.mx`) | Clases |
|---|---|
| `entrega` | `domain/{FormatoEntrega, FormatoEntregaDetalle, TipoEntrega}`, `repository/FormatoEntregaRepository`, `dto/{EntregaDTO, DetalleDTO, CreateOrUpdateEntregaDTO, CreateOrUpdateDetalleDTO}`, `mapper/EntregaMapper`, `service/EntregaService` e `impl`, `controller/EntregaController` |
| `notificacion` | `event/EntregaCreadaEvent`; un método nuevo en `NotificacionListener` |

Se modifica `GestikApplicationTests` (un `@MockitoBean`). Pruebas nuevas: `EntregaServiceImplTest` y un caso en `NotificacionListenerTest`. Sin cambios de esquema ni dependencias nuevas.

## Modelo: entidades y mapeo JPA
| Entidad (tabla) | Notas |
|---|---|
| `FormatoEntrega` (`formato_entrega`) | `folio`, `fecha`, `subtotal`, `saldo` con `insertable = false, updatable = false`; `iva` y `total` los escribe la app. `tipoEntrega` con `@Enumerated(STRING) @JdbcTypeCode(SqlTypes.NAMED_ENUM)`. `@ManyToOne` LAZY a cliente, vendedor, medio, sucursal de salida, método y estatus (obligatorias) y a sucursal de entrega y dirección (opcionales). `activoEntrega` |
| `FormatoEntregaDetalle` (`formato_entrega_detalle`) | `importe` solo lectura; `producto` opcional; `@OneToMany(mappedBy, cascade = ALL, orphanRemoval = true)` + `@OrderBy` en la entrega |
| `TipoEntrega` | `enum { Domicilio, Envio, Sucursal }`, igual que en la BD |

## DTOs y validaciones
- Reglas de RF-09-06 con `jakarta.validation`; `detalle` `@NotEmpty List<@NotNull @Valid …>`.
- `tipoEntrega` entra como el `enum`: un valor desconocido responde 400 (JSON ilegible).
- El constructor compacto limpia textos y convierte en 0 `descuento`, `costoEnvio` y `anticipo` omitidos.

## Lógica del servicio
- **Crear:** revisar RN-09-01 y `fechaEntrega ≥ hoy` (zona de México) → resolver referencias activas (vendedor con sucursal) → calcular importes → armar entrega y detalle → `saveAndFlush` → `entityManager.refresh` → publicar `EntregaCreadaEvent` → DTO.
- **Actualizar:** `buscarActiva` → `fechaEntrega ≥ fecha` guardada → mismas reglas → si cambia el vendedor, el prefijo de su sucursal debe ser el del folio → `clear()` + `addAll()` del detalle → flush y refresh.
- **Importes (en Java, antes de guardar):** `subtotal = Σ cantidad × precioUnitario`; si `descuento > subtotal` → 400; `base = subtotal − descuento + costoEnvio`; `iva = base × tasaIva` con `setScale(2, HALF_UP)` (igual que `ROUND` de PostgreSQL); `total = base + iva`; si `anticipo > total` → 400. Como todo se valida antes de insertar, un error no toca el folio.
- **Eliminar:** `activoEntrega = false`.
- **Correo:** el evento lleva los textos resueltos (destino: dirección o nombre de la sucursal; productos como líneas `cantidad × descripción`).

## Decisiones técnicas (y alternativas descartadas)
- **IVA y total calculados antes de insertar:** son columnas `NOT NULL` que llena la app; no hace falta una segunda escritura tras el `refresh`. El `subtotal` lo guarda el trigger y coincide porque cada importe es exacto a 2 decimales.
- **El texto de la dirección** reutiliza `OrdenServicioMapper.textoDireccion`, movido a `DireccionMapper` para que no dependa un módulo del otro.
- **Referencias:** cada servicio resuelve las suyas; no se crea una capa común para dos usos.

## Riesgos
- El mapeo del `enum` nativo de PostgreSQL en Yugabyte solo se confirma en la verificación local.
- Dos altas simultáneas en la misma sucursal (órdenes o entregas) compiten por `folio_ultimo`; una puede fallar con 500.
- Endpoint abierto hasta la spec 11.

## Verificación
| CA | Cómo |
|---|---|
| 01 | `./mvnw -q verify` |
| 02–06, 08 | Script de peticiones HTTP contra el perfil `local`; `folio_ultimo` y huérfanos con `psql` |
| 07 | Log de la app, con un cliente de prueba **sin correo** y revisando que se publica la omisión |
| 09 | `docker build`, `docker run --env-file .env` |
| 10 | Peticiones a Render tras el merge |

Las entregas de prueba consumen folios; su borrado en la BD se confirma con el usuario junto con los datos pendientes de la spec 08.
