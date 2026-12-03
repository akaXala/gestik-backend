# Spec 10 — Archivos de órdenes y entregas (subida, procesamiento, almacenamiento y descarga)
**Estado:** Implementada · **Rúbrica:** Gestión de archivos (10), Swagger UI (10) · **Depende de:** Specs 01, 07, 08 y 09

## Objetivo
Adjuntar comprobantes (fotos o PDF) a una orden de servicio o a una entrega, validarlos, guardarlos en la base de datos (el disco de Render es efímero) y recuperarlos.

## Historias de usuario
- Como técnico quiero subir la foto de la instalación a su orden, para dejar evidencia.
- Como vendedor quiero adjuntar el comprobante de pago a una entrega, para consultarlo después.
- Como encargado quiero ver y descargar los archivos de un folio.

## Requisitos funcionales
- **RF-10-01 (subir):** `POST /ordenes-servicio/{id}/archivos` y `POST /entregas/{id}/archivos`, `multipart/form-data` con `archivo` (obligatorio) e `idEmpleado` (opcional). Un archivo por petición.
- **RF-10-02 (procesar):** el tipo se detecta por los primeros bytes (JPEG `FF D8 FF`, PNG `89 50 4E 47`, PDF `25 50 44 46`), sin confiar en la extensión ni en el `Content-Type` recibido; se limpia el nombre y se calcula el SHA-256.
- **RF-10-03 (guardar):** en la tabla `archivos` (`BYTEA`). Nada se escribe en el disco como almacenamiento.
- **RF-10-04 (listar):** `GET /ordenes-servicio/{id}/archivos` y `GET /entregas/{id}/archivos` → solo activos, ordenados por id y sin leer el contenido.
- **RF-10-05 (metadatos):** `idArchivo`, `nombreOriginal`, `tipoMime`, `tamanoBytes`, `hashSha256`, `fechaSubida`, `idOrden`, `idEntrega`, `idEmpleado`, `nombreEmpleado`.
- **RF-10-06 (descargar):** `GET /archivos/{id}` → los bytes idénticos a los subidos, con `Content-Type` detectado, `Content-Length`, `Content-Disposition: inline; filename="…"` (acentos incluidos) y `X-Content-Type-Options: nosniff`.
- **RF-10-07 (eliminar):** `DELETE /archivos/{id}` → 204, borrado lógico (`activo_archivo = false`).
- **RF-10-08:** Swagger documenta los 6 endpoints con sus códigos y permite elegir el archivo en «Try it out».

## Reglas de negocio
- **RN-10-01:** solo JPEG, PNG o PDF según sus bytes → si no, 400. Archivo ausente o vacío → 400; petición que no sea `multipart` → 400 (nunca 500).
- **RN-10-02:** máximo 5 MB por archivo (petición 6 MB) → si no, 413.
- **RN-10-03:** el mismo contenido (hash) no puede estar activo dos veces en la misma orden o entrega → 409. Sí puede estar en folios distintos o volver a subirse tras eliminarlo.
- **RN-10-04:** el archivo pertenece a una orden **o** a una entrega, que DEBE existir y estar activa → si no, 404. Los archivos de un folio eliminado tampoco se listan ni se descargan (404).
- **RN-10-05:** `idEmpleado`, si viene, DEBE ser un empleado activo → si no, 400.
- **RN-10-06:** el nombre se guarda sin rutas, caracteres de control ni comillas, de máximo 255 caracteres; si queda vacío se usa `archivo` con la extensión del tipo detectado.
- **RN-10-07:** el contenido y el nombre de los archivos no se registran en los logs.

## Contrato de la API
Base: `/api/v1/gestik`

| Método | Ruta | Entrada | Respuesta OK | Errores |
|---|---|---|---|---|
| POST | `/ordenes-servicio/{id}/archivos` | multipart `archivo`, `idEmpleado?` | 201 `MensajeResponse` con metadatos | 400, 404, 409, 413, 500 |
| GET | `/ordenes-servicio/{id}/archivos` | — | 200 lista | 400, 404, 500 |
| POST | `/entregas/{id}/archivos` | multipart `archivo`, `idEmpleado?` | 201 `MensajeResponse` con metadatos | 400, 404, 409, 413, 500 |
| GET | `/entregas/{id}/archivos` | — | 200 lista | 400, 404, 500 |
| GET | `/archivos/{id}` | — | 200 bytes | 400, 404, 500 |
| DELETE | `/archivos/{id}` | — | 204 | 400, 404, 500 |

## Criterios de aceptación
- **CA-10-01:** `./mvnw -q verify` pasa sin variables ni BD, con pruebas del servicio (tipos, vacío, duplicado, nombre, folio inactivo).
- **CA-10-02:** subir un JPEG, un PNG y un PDF a una orden y a una entrega → 201 con tipo, tamaño y SHA-256 correctos; la lista los muestra sin contenido.
- **CA-10-03:** descargar cada uno → mismo SHA-256 que el original y cabeceras de RF-10-06; un nombre con acentos y espacios se conserva.
- **CA-10-04:** texto renombrado a `.jpg`, archivo vacío, sin campo `archivo`, cuerpo JSON o empleado inactivo → 400; mayor de 5 MB → 413. Nada se guarda.
- **CA-10-05:** repetir el archivo en el mismo folio → 409; en otro folio → 201; tras eliminarlo, vuelve a admitirse.
- **CA-10-06:** `DELETE` → 204; después descarga y segundo `DELETE` → 404 y sale de la lista. Orden o entrega inexistente o eliminada → 404.
- **CA-10-07:** Swagger muestra los 6 endpoints y desde «Try it out» se puede subir un archivo.
- **CA-10-08:** en Docker, subir → listar → descargar (hash igual) → eliminar.
- **CA-10-09:** en Render, tras el merge, lo mismo que CA-10-08.

## Fuera de alcance
Miniaturas, redimensionado o antivirus; varios archivos por petición; adjuntarlos a los correos; otros formatos; permisos (spec 11).

## Supuestos y preguntas abiertas
- **S1 — «Procesamiento».** Se entiende como validación por contenido, limpieza del nombre y hash. Las miniaturas serían un extra y no se hacen.
- **S2 — Extensión.** Si no coincide con el contenido (un PNG llamado `.jpg`) se acepta y se conserva el nombre; manda el tipo detectado.
- **S3 — Validez interna.** Solo se revisan los bytes iniciales; un archivo dañado con cabecera correcta se acepta.
- **S4 — Duplicados simultáneos.** La regla se valida en el servicio (no hay `UNIQUE` y no se cambia el esquema); dos subidas idénticas al mismo instante podrían pasar.
- **S5 — Espacio.** Los archivos ocupan la BD del plan gratuito; no se pone cuota.
