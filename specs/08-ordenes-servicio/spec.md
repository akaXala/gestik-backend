# Spec 08 — Órdenes de servicio (CRUD, técnicos y correo)
**Estado:** Implementada · **Rúbrica:** Lógica de negocio con CRUD de todas las entidades (15), Correo SMTP automático (10), Swagger UI (10) · **Depende de:** Specs 01, 03, 04, 05, 06 y 07

## Objetivo
Registrar los folios de instalación de pantallas con sus pantallas, materiales, soportes y técnicos. La base de datos asigna el folio según la sucursal del responsable y calcula los totales; el cliente y los técnicos reciben un correo.

## Historias de usuario
- Como vendedor quiero levantar una orden de instalación y obtener su folio y total, para confirmarlos al cliente.
- Como responsable quiero asignar uno o varios técnicos, para que cada uno reciba los datos de la visita.
- Como cliente quiero recibir un correo con mi folio, fecha, hora, dirección y total.

## Requisitos funcionales
- **RF-08-01:** DEBEN existir listar, consultar, crear, actualizar y eliminar en `/ordenes-servicio`, y `PUT /ordenes-servicio/{id}/tecnicos`. Las tablas hijas se manejan solo a través de la orden.
- **RF-08-02:** La orden sale (en listado y consulta) como: `idOrden`, `folio`, `fechaCreacion`, `fechaInstalacion`, `horaInstalacion`, `observaciones`, `ivaServicioTasa`, `ivaMaterialTasa`, `subtotal`, `iva`, `total`, `anticipo`, `saldo`; id y nombre de cliente, dirección (con su texto completo), medio de contacto, empleado responsable, estatus de pago, método de pago y disponibilidad (nulos si no hay); y las listas `pantallas`, `materiales`, `soportes` (cada fila con su `total`) y `tecnicos` (`idEmpleado`, `nombre`).
- **RF-08-03:** `folio`, `fechaCreacion`, `subtotal`, `iva`, `total`, `saldo` y el `total` de cada fila los pone la BD; no se aceptan en la entrada y la respuesta de `POST`/`PUT` DEBE traerlos ya calculados.
- **RF-08-04:** `PUT /{id}` reemplaza la cabecera y las tres listas completas (una lista omitida o vacía borra esas filas). No toca los técnicos.
- **RF-08-05:** `PUT /{id}/tecnicos` recibe `{ "idEmpleados": [1, 5] }` y reemplaza la lista completa; vacía = sin técnicos.
- **RF-08-06:** Listado solo de activas, ordenado por id; `GET /{id}` inexistente o inactiva → 404. `POST` → 201, `PUT` → 200, `DELETE` → 204 con borrado lógico (`activo_orden = false`).
- **RF-08-07:** Validaciones (400, mensajes en español):

  | Campo | Obligatorio | Regla |
  |---|---|---|
  | `fechaInstalacion`, `horaInstalacion` | sí | `AAAA-MM-DD`, `HH:mm` |
  | `observaciones` | no | máx. 500 |
  | `ivaServicioTasa`, `ivaMaterialTasa` | sí | 0 a 1, máx. 4 decimales |
  | `anticipo` | no (0) | ≥ 0, máx. 2 decimales |
  | `idCliente`, `idDireccion`, `idMedioContacto`, `idEmpleado`, `idEstatusPago`, `idMetodo` | sí | ver RN-08-01 y RN-08-02 |
  | `idDisponibilidad` | no | debe existir |
  | pantalla: `tamanoPantallas` | sí | `32-43`, `49-55`, `65-75`, `85+` |
  | pantalla: `muroFirme`, `plafonFalso`, `techo`, `desmontaje` | no (0) | ≥ 0, importes de hasta 8 enteros y 2 decimales |
  | material: `idProducto` | no | producto activo |
  | material: `descripcion` | sí | máx. 150 |
  | soporte: `descripcion` | sí | `Fijo`, `Inclinable`, `Articulado`, `Pedestal`, `Techo` |
  | material y soporte: `cantidad`, `precioUnitario` | sí | cantidad ≥ 1; precio ≥ 0 |

- **RF-08-08:** Al crear una orden se envía correo al cliente con folio, fecha y hora de instalación, dirección y total (`OrdenServicioCreadaEvent`).
- **RF-08-09:** Al asignar técnicos se envía un correo a cada uno con folio, fecha, hora, dirección, cliente, teléfono y observaciones (`TecnicosAsignadosEvent`).
- **RF-08-10:** Todos los endpoints y DTOs DEBEN quedar documentados en Swagger, con ejemplos que funcionen contra los datos del script.

## Reglas de negocio
- **RN-08-01 (dirección):** la dirección DEBE existir, estar activa y ser del cliente → si no, 400.
- **RN-08-02 (referencias activas):** cliente, empleados, productos, medio de contacto y método de pago DEBEN existir y estar activos; estatus de pago y disponibilidad DEBEN existir → si no, 400.
- **RN-08-03 (fecha):** al crear, `fechaInstalacion` es hoy (hora de México) o posterior. Al actualizar no se exige, para poder corregir órdenes ya pasadas.
- **RN-08-04 (folio):** lo genera la BD con la sucursal del empleado responsable, que DEBE tener sucursal → si no, 400.
- **RN-08-05 (inmutables):** folio, fecha de creación y sucursal de origen no cambian. En el `PUT` el responsable puede cambiar solo por otro de la **misma sucursal** del folio → si no, 400.
- **RN-08-06 (anticipo):** el anticipo no puede superar el total calculado → 400, y no se guarda nada (el contador de folios tampoco avanza).
- **RN-08-07 (correo):** se envía solo tras el commit y de forma asíncrona. Sin correo registrado se omite con `log.info`; un fallo SMTP nunca tumba la petición.
- **RN-08-08 (borrado):** eliminar conserva filas hijas y técnicos; el folio no se reutiliza.

## Contrato de la API
Base: `/api/v1/gestik`

| Método | Ruta | Entrada | Respuesta OK | Errores |
|---|---|---|---|---|
| GET | `/ordenes-servicio` | — | 200 lista | 500 |
| GET | `/ordenes-servicio/{id}` | — | 200 orden | 400, 404, 500 |
| POST | `/ordenes-servicio` | orden con `pantallas`, `materiales`, `soportes` | 201 `MensajeResponse` con la orden | 400, 409, 500 |
| PUT | `/ordenes-servicio/{id}` | igual que `POST` | 200 `MensajeResponse` con la orden | 400, 404, 409, 500 |
| PUT | `/ordenes-servicio/{id}/tecnicos` | `{idEmpleados}` | 200 `MensajeResponse` con la orden | 400, 404, 409, 500 |
| DELETE | `/ordenes-servicio/{id}` | — | 204 | 400, 404, 500 |

## Criterios de aceptación
- **CA-08-01:** `./mvnw -q verify` pasa sin variables ni BD, con pruebas del servicio (reglas RN-08-01…06 y publicación de eventos).
- **CA-08-02:** `GET /ordenes-servicio` → 200 con las órdenes del script; TX-0001 muestra subtotal 2589.97, IVA 366.40, total 2956.37, sus hijos y sus técnicos.
- **CA-08-03:** `POST` válido con responsable de Texcoco → 201 con folio `TX-NNNN` y totales iguales a los calculados a mano (IVA de pantallas y de materiales por separado; soportes sin IVA). Con responsable de Plutarco → `PL-NNNN`.
- **CA-08-04:** Dirección ajena, fecha pasada, referencia inexistente o inactiva, tamaño o soporte fuera de la lista, cantidad 0 o anticipo mayor que el total → 400 con mensaje claro; no se crea la orden ni avanza el folio.
- **CA-08-05:** `PUT` que reemplaza las listas → 200, totales recalculados, folio y fecha de creación intactos, sin filas huérfanas y con los técnicos sin cambio. Responsable de otra sucursal → 400.
- **CA-08-06:** `PUT /{id}/tecnicos` → 200 con la lista nueva; repetidos cuentan una vez; empleado inactivo o inexistente → 400; lista vacía la limpia; orden inexistente → 404.
- **CA-08-07:** `DELETE` → 204; después `GET /{id}`, `PUT` y un segundo `DELETE` → 404, y sale del listado.
- **CA-08-08:** Crear una orden y asignar técnicos con correos reales → llegan el correo del cliente y uno por técnico; cliente sin correo → 201 y `INFO` de omisión.
- **CA-08-09:** Swagger muestra las 6 operaciones de «Órdenes de servicio» con todos sus códigos, y los ejemplos funcionan.
- **CA-08-10:** En Docker, `GET /ordenes-servicio` y un ciclo crear → consultar → eliminar funcionan.
- **CA-08-11:** En Render (tras el merge), lo mismo que CA-08-10 y llega el correo de la orden creada.

## Fuera de alcance
Paginación y filtros; consultar órdenes inactivas o restaurarlas; endpoints propios para las tablas hijas; correo al actualizar o cancelar; control de agenda (choques de horario de técnicos); archivos adjuntos (spec 10); permisos (spec 11).

## Supuestos y preguntas abiertas
- **S1 — Técnicos aparte.** `POST` no recibe técnicos; se asignan con su `PUT`.
- **S2 — Quién puede ser técnico.** Cualquier empleado activo, de cualquier sucursal, aunque no tenga usuario ni rol «Técnico» (hay instaladores sin acceso).
- **S3 — Reasignación.** Cada `PUT /tecnicos` notifica a toda la lista enviada, no solo a los nuevos.
- **S4 — Orden vacía.** Se permite una orden sin pantallas, materiales ni soportes (total 0), para apartar la fecha.
- **S5 — Material.** `descripcion` y `precioUnitario` los manda el cliente aunque haya `idProducto`; no se copian del catálogo.
- **S6 — Estatus y anticipo.** No se fuerza coherencia entre estatus de pago y anticipo.
