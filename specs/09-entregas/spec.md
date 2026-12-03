# Spec 09 — Entregas (formato de entrega con detalle, IVA y correo)
**Estado:** Implementada · **Rúbrica:** Lógica de negocio con CRUD de todas las entidades (15), Correo SMTP automático (10), Swagger UI (10) · **Depende de:** Specs 01, 03, 04, 05, 06, 07 y 08

## Objetivo
Registrar la venta y entrega de productos a domicilio, por envío o en sucursal. La BD asigna el folio según la sucursal del vendedor y suma el detalle; la API calcula IVA y total, y el cliente recibe un correo.

## Historias de usuario
- Como vendedor quiero levantar un formato de entrega y obtener folio, IVA, total y saldo, para cobrarle al cliente.
- Como encargado quiero que el tipo de entrega exija dirección o sucursal según corresponda, para no despachar a ciegas.
- Como cliente quiero recibir un correo con mi folio, fecha de entrega, destino y total.

## Requisitos funcionales
- **RF-09-01:** DEBEN existir listar, consultar, crear, actualizar y eliminar en `/entregas`. El detalle se maneja solo a través de la entrega.
- **RF-09-02:** La entrega sale (listado y consulta) como: `idEntrega`, `folio`, `fecha`, `tipoEntrega`, `fechaEntrega`, `observaciones`, `subtotal`, `descuento`, `costoEnvio`, `tasaIva`, `iva`, `total`, `anticipo`, `saldo`; id y nombre de cliente, vendedor, medio de contacto, sucursal de salida, sucursal de entrega, método y estatus de pago; id y texto de la dirección; y `detalle` (`idDetalle`, `idProducto`, `descripcion`, `cantidad`, `precioUnitario`, `importe`). Lo que no aplique al tipo va nulo.
- **RF-09-03:** `folio`, `fecha`, `subtotal`, `saldo` e `importe` los pone la BD; `iva` y `total` los calcula la API. Ninguno se acepta en la entrada, y `POST`/`PUT` DEBEN devolverlos calculados.
- **RF-09-04:** `PUT /{id}` reemplaza cabecera y detalle completos.
- **RF-09-05:** Listado solo de activas, ordenado por id; `GET /{id}` inexistente o inactiva → 404. `POST` → 201, `PUT` → 200, `DELETE` → 204 con borrado lógico (`activo_entrega = false`).
- **RF-09-06:** Validaciones (400, mensajes en español):

  | Campo | Obligatorio | Regla |
  |---|---|---|
  | `tipoEntrega` | sí | `Domicilio`, `Envio`, `Sucursal` |
  | `fechaEntrega` | sí | `AAAA-MM-DD` |
  | `observaciones` | no | máx. 500 |
  | `descuento`, `costoEnvio`, `anticipo` | no (0) | ≥ 0, máx. 2 decimales |
  | `tasaIva` | sí | 0 a 1, máx. 4 decimales |
  | `idCliente`, `idVendedor`, `idMedioContacto`, `idSucursalSalida`, `idMetodo`, `idEstatusPago` | sí | ver RN-09-02 |
  | `idDireccion`, `idSucursalEntrega` | según tipo | ver RN-09-01 |
  | `detalle` | sí | al menos una fila |
  | fila: `idProducto` | no | producto activo |
  | fila: `descripcion` | sí | máx. 150 |
  | fila: `cantidad`, `precioUnitario` | sí | cantidad ≥ 1; precio ≥ 0 |

- **RF-09-07:** Al crear una entrega se publica `EntregaCreadaEvent` y se envía correo al cliente con folio, tipo, fecha de entrega, destino (dirección o sucursal), productos, total y saldo.
- **RF-09-08:** Endpoints y DTOs documentados en Swagger, con ejemplos que funcionen contra los datos del script.

## Reglas de negocio
- **RN-09-01 (tipo):** `Sucursal` exige `idSucursalEntrega` y no admite `idDireccion`; `Domicilio` y `Envio` exigen `idDireccion` y no admiten `idSucursalEntrega` → si no, 400.
- **RN-09-02 (referencias):** cliente, vendedor, productos, medio de contacto, método de pago y sucursales DEBEN existir y estar activos; el estatus de pago DEBE existir; la dirección DEBE estar activa y ser del cliente → si no, 400.
- **RN-09-03 (fechas):** `fechaEntrega` no puede ser anterior a la `fecha` del formato (al crear, hoy en hora de México).
- **RN-09-04 (folio):** lo genera la BD con la sucursal del vendedor, que DEBE tener sucursal. En el `PUT` folio y fecha no cambian, y el vendedor solo puede cambiar por otro de la sucursal del folio.
- **RN-09-05 (importes):** `subtotal` = suma de `cantidad × precioUnitario`; `iva = redondear((subtotal − descuento + costoEnvio) × tasaIva, 2)`; `total = subtotal − descuento + costoEnvio + iva`.
- **RN-09-06 (límites):** `descuento` no puede superar el subtotal ni `anticipo` el total → 400, sin guardar nada ni avanzar el folio.
- **RN-09-07 (correo):** tras el commit y asíncrono; sin correo se omite con `log.info`; un fallo SMTP no tumba la petición.
- **RN-09-08 (borrado):** conserva el detalle; el folio no se reutiliza.

## Contrato de la API
Base: `/api/v1/gestik`

| Método | Ruta | Entrada | Respuesta OK | Errores |
|---|---|---|---|---|
| GET | `/entregas` | — | 200 lista | 500 |
| GET | `/entregas/{id}` | — | 200 entrega | 400, 404, 500 |
| POST | `/entregas` | entrega con `detalle` | 201 `MensajeResponse` con la entrega | 400, 409, 500 |
| PUT | `/entregas/{id}` | igual que `POST` | 200 `MensajeResponse` con la entrega | 400, 404, 409, 500 |
| DELETE | `/entregas/{id}` | — | 204 | 400, 404, 500 |

## Criterios de aceptación
- **CA-09-01:** `./mvnw -q verify` pasa sin variables ni BD, con pruebas del servicio (cálculos, RN-09-01…06 y evento).
- **CA-09-02:** `GET /entregas` → 200 con las tres del script; TX-0003 muestra subtotal 399.97, IVA 88.00, total 637.97; PL-0002 subtotal 1349.97, IVA 240.00, total 1739.97.
- **CA-09-03:** `POST` válido de cada tipo → 201 con folio según la sucursal del vendedor e importes iguales a los calculados a mano, incluido un caso con redondeo.
- **CA-09-04:** Combinación inválida de tipo/dirección/sucursal, dirección ajena, fecha pasada, referencia inexistente o inactiva, detalle vacío, cantidad 0, descuento mayor que el subtotal o anticipo mayor que el total → 400; no se crea nada ni avanza el folio.
- **CA-09-05:** `PUT` que cambia tipo y detalle → 200, importes recalculados, folio y fecha intactos, sin filas huérfanas; vendedor de otra sucursal → 400.
- **CA-09-06:** `DELETE` → 204; después `GET`, `PUT` y `DELETE` → 404, y sale del listado.
- **CA-09-07:** Al crear, el log muestra el envío del correo o su omisión si el cliente no tiene correo. La llegada a la bandeja se prueba en un flujo posterior.
- **CA-09-08:** Swagger muestra las 5 operaciones de «Entregas» con sus códigos y los ejemplos funcionan.
- **CA-09-09:** En Docker, listado y ciclo crear → consultar → eliminar.
- **CA-09-10:** En Render, tras el merge, lo mismo que CA-09-09.

## Fuera de alcance
Paginación y filtros; inventario o existencias; estados de seguimiento del envío; copiar precio o nombre desde el catálogo; correo al actualizar o cancelar; archivos adjuntos (spec 10); permisos (spec 11).

## Supuestos y preguntas abiertas
- **S1 — Detalle obligatorio.** Una entrega sin productos no se permite (a diferencia de la orden, que puede apartar fecha).
- **S2 — Costo de envío.** Se acepta en cualquier tipo, también `Sucursal`.
- **S3 — Sucursales.** La de salida no tiene que ser la del folio y puede coincidir con la de entrega.
- **S4 — Detalle.** `descripcion` y `precioUnitario` los manda quien llama, aunque haya `idProducto`.
- **S5 — Estatus y anticipo.** No se fuerza coherencia entre ellos.
- **S6 — Pruebas de correo y cobertura.** Por decisión del usuario, la llegada de correos se prueba después y la cobertura de Sonar se ignora.
