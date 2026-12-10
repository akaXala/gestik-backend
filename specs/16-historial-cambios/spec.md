# Spec 16 — Historial de cambios de los folios
**Estado:** Implementada · **Rúbrica:** extra (CRUD, BD) · **Depende de:** specs 06, 08, 09 y 11 · Pedida por el equipo el 2026-12-10 (spec 06 del front, decisión S7).

## Objetivo
Desde la spec 06 del front, las órdenes y entregas guardadas se pueden editar, y el cliente y la dirección se pueden corregir. Hoy no queda rastro de esos cambios. El negocio necesita saber **quién cambió qué y cuándo** en cada folio, con el valor anterior y el nuevo, sobre todo cuando cambian importes, fechas o el cliente de un folio ya impreso.

## Historias de usuario
- Como vendedor o administrador quiero ver el historial de un folio para saber quién lo creó, quién lo modificó y qué valores tenía antes.
- Como administrador quiero que una corrección del cliente quede anotada en sus folios, porque cambia lo que muestran aunque nadie haya editado el folio.

## Requisitos funcionales
- RF-16-01: Al **crear** una orden o una entrega, el sistema DEBE registrar una entrada `Creación` con el usuario y la fecha, sin cambios.
- RF-16-02: Al **editar** (`PUT /ordenes-servicio/{id}`, `PUT /entregas/{id}`), DEBE registrar una entrada `Edición` con la lista de campos que cambiaron: `campo`, `antes` y `despues`.
- RF-16-03: Al **asignar técnicos** (`PUT /ordenes-servicio/{id}/tecnicos`), DEBE registrar una entrada `Técnicos` con la lista anterior y la nueva.
- RF-16-04: Al **corregir un cliente** (`PUT /clientes/{id}`), DEBE registrar una entrada `Cliente` en cada folio **activo** de ese cliente, con los campos que cambiaron (nombre, empresa, teléfono, correo).
- RF-16-05: Al **modificar una dirección** (`PUT /clientes/{id}/direcciones/{idDireccion}`), DEBE registrar una entrada `Dirección` en cada folio activo que la usa, con el texto anterior y el nuevo.
- RF-16-06: `GET /ordenes-servicio/{id}/historial` y `GET /entregas/{id}/historial` DEBEN devolver las entradas del folio, **de la más reciente a la más antigua**.

## Reglas de negocio
- RN-16-01: Los valores se guardan **como texto legible**, tal como los ve el usuario (nombres, no ids; fechas `AAAA-MM-DD`; horas `HH:MM`; importes con 2 decimales). Son una foto del momento: no cambian aunque después cambie el catálogo.
- RN-16-02: Los campos comparados son los que muestra el folio:
  - **Orden:** fecha y hora de instalación, cliente, dirección, medio de contacto, responsable, estatus de pago, método de pago, disponibilidad de soporte, observaciones, IVA de servicio, IVA de material, anticipo, pantallas, materiales, soportes y total.
  - **Entrega:** tipo de entrega, fecha de entrega, cliente, dirección, sucursal de entrega, vendedor, medio de contacto, método de pago, estatus de pago, observaciones, descuento, costo de envío, anticipo, productos y total.
  - Las listas (pantallas, materiales, soportes, productos, técnicos) se comparan completas y se guardan como texto, un renglón por elemento (p. ej. `2 × NB-X200 a $199.99`).
- RN-16-03: Una edición **sin cambios reales** no registra nada. Tampoco un `PUT /tecnicos` con la misma lista ni un `PUT /clientes` con los mismos datos.
- RN-16-04: El usuario es el de las credenciales de la petición (HTTP Basic). El historial muestra su nombre de usuario y, si tiene, el nombre del empleado.
- RN-16-05: El historial se guarda **en la misma transacción** que el cambio: si el cambio falla, no queda entrada; si el historial falla, el cambio no se guarda.
- RN-16-06: El historial **no se edita ni se borra** por la API. Cancelar un folio no borra su historial (queda en la BD).
- RN-16-07: Lo puede consultar cualquier rol autenticado (como el resto de los `GET`). Un folio cancelado o inexistente responde 404, igual que `GET /{id}`.
- RN-16-08: Los folios creados antes de esta spec no tienen entradas anteriores; su historial empieza con el primer cambio posterior.
- RN-16-09: La fecha y hora de cada entrada es la de México (`America/Mexico_City`), aunque el servidor esté en otra zona. *(Agregada al verificar en local: el `DEFAULT CURRENT_TIMESTAMP` toma la zona de la conexión, que en Render es UTC.)*

## Cambio en la base de datos (requiere aprobación, CLAUDE.md §2.5)
Tabla nueva en `db/gestik.sql`, que solo agrega y no modifica nada de lo existente. Se ejecuta una vez en Yugabyte con `CREATE TABLE`, sin `DROP` ni volver a correr el script.

| Columna | Tipo | Nota |
|---|---|---|
| `id_historial` | `SERIAL PK` | |
| `id_orden` / `id_entrega` | `INT` FK | uno u otro (`CHECK` como en `archivos`) |
| `id_usuario` | `INT NOT NULL` FK a `usuarios` | quién hizo el cambio |
| `fecha` | `TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `accion` | `VARCHAR(20) NOT NULL` con `CHECK` | `Creación`, `Edición`, `Técnicos`, `Cliente`, `Dirección` |
| cambios | (en el plan) | lista de `campo`, `antes`, `despues` |

Con índices por `id_orden` y por `id_entrega`.

## Contrato de la API
| Método | Ruta | Entrada | Respuesta OK | Errores |
|---|---|---|---|---|
| GET | `/ordenes-servicio/{id}/historial` | — | 200 `[HistorialDTO]` (vacío = `[]`) | 401 · 404 |
| GET | `/entregas/{id}/historial` | — | 200 `[HistorialDTO]` | 401 · 404 |

```json
{
  "idHistorial": 12,
  "fecha": "2026-12-10T18:42:05",
  "accion": "Edición",
  "nombreUsuario": "amartinezh",
  "nombreEmpleado": "Ana Martínez",
  "cambios": [
    { "campo": "Fecha de instalación", "antes": "2026-12-20", "despues": "2026-12-27" },
    { "campo": "Anticipo", "antes": "0.00", "despues": "500.00" },
    { "campo": "Total", "antes": "1691.99", "despues": "2155.98" }
  ]
}
```

Los endpoints existentes no cambian su contrato: solo registran el historial.

## Criterios de aceptación
- CA-16-01: Dado un usuario autenticado, cuando crea una orden y una entrega, entonces el historial de cada una tiene una entrada `Creación` con su usuario y `cambios: []`.
- CA-16-02: Cuando edita una orden cambiando la fecha, un material y el anticipo, el historial agrega una entrada `Edición` con exactamente esos campos y el total, con sus valores anterior y nuevo.
- CA-16-03: Cuando edita una entrega cambiando el tipo (domicilio → sucursal) y el descuento, la entrada trae tipo, dirección, sucursal de entrega, descuento y total.
- CA-16-04: Un `PUT` con los mismos datos (orden, entrega, técnicos o cliente) no agrega entradas.
- CA-16-05: Cambiar los técnicos agrega una entrada `Técnicos` con la lista anterior y la nueva.
- CA-16-06: Corregir el nombre y el correo de un cliente con dos folios activos agrega una entrada `Cliente` en cada uno; un folio cancelado de ese cliente no recibe entrada.
- CA-16-07: Modificar una dirección agrega una entrada `Dirección` en los folios activos que la usan.
- CA-16-08: El historial sale de la más reciente a la más antigua; un folio sin entradas responde `200 []`; un folio inexistente o cancelado responde 404; sin credenciales, 401.
- CA-16-09: Si el cambio falla (p. ej. 400 por una regla de negocio), no queda entrada en el historial.
- CA-16-10: `./mvnw -q verify` pasa, con pruebas de la comparación de campos y de "sin cambios no registra"; Swagger documenta los dos endpoints; Sonar sin issues abiertos; verificado en Render tras el merge.

## Fuera de alcance
- Historial de catálogos, productos, empleados o usuarios.
- Historial del cliente fuera de sus folios (p. ej. un cliente sin folios).
- Deshacer un cambio desde el historial.
- Registrar los comprobantes (archivos) subidos o dados de baja.
- Registrar la cancelación de un folio por la API (al cancelarlo, su historial deja de consultarse).
- La pantalla del historial (spec 07 del front).

## Supuestos y preguntas abiertas
- S1 — Se registra quién y cuándo, no desde dónde (sin IP ni navegador).
- S2 — Un `POST` de dirección nueva no se registra por sí solo: cuando un folio pasa a usarla, aparece como cambio de «Dirección» en la `Edición` del folio.
- S3 — Las entradas `Cliente` y `Dirección` se escriben en la transacción del `PUT` del cliente o de la dirección, en cada folio activo afectado (órdenes y entregas).
