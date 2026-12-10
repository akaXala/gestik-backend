# Tareas 16 — Historial de cambios de los folios
- [x] T01 Tabla `historial_folio` en `db/gestik.sql` y creada en Yugabyte (`CREATE TABLE`, índices y `GRANT SELECT` al rol `profesor`) → `feat(bd): tabla del historial de folios [spec-16]`
- [x] T02 Módulo `historial`: entidad, conversor JSONB, repositorio, DTOs, `ComparadorFolio` y `HistorialService`, con pruebas (RF-16-01…06, RN-16-01…05) → `feat(historial): registrar cambios de los folios [spec-16]`
- [x] T03 Registrar `Creación`, `Edición` y `Técnicos` en órdenes y entregas, con pruebas (RF-16-01…03) → `feat(historial): registrar altas, ediciones y técnicos [spec-16]`
- [x] T04 Registrar `Cliente` y `Dirección` en los folios activos afectados (RF-16-04, 05) → `feat(historial): registrar correcciones de cliente y dirección [spec-16]`
- [x] T05 `GET /ordenes-servicio/{id}/historial` y `GET /entregas/{id}/historial` con Swagger y caso de seguridad (RF-16-06, RN-16-07) → `feat(historial): consultar el historial de un folio [spec-16]`
- [x] T06 Sonar: 0 issues abiertos y Quality Gate OK
  - Resultado (2026-12-10): el código de la spec no tuvo issues. Se corrigieron 2 issues previos de `ProductoServiceImpl` (`java:S1192` y `java:S5411`, commit `refactor(producto)`). 0 issues abiertos; la Quality Gate solo marca `new_coverage`, que se ignora por decisión del 2026-12-02.
- [x] T07 Verificar CA-16-01…10 (local, Docker y Render tras el merge), registrar el resultado y dar de baja los datos de prueba

## Resultado de la verificación
Local (perfil `local`, misma BD de Yugabyte) y Docker, 2026-12-10, sesión de vendedor `amartinezh` (front en `localhost:4300` con proxy al backend local). Datos: cliente ZZ-prueba-6 (801), dirección 701, órdenes TX-0019 (501), TX-0020 (502) y TX-0021 (503), entrega TX-0022 (601).

| CA | Resultado | Evidencia |
|----|-----------|-----------|
| CA-16-01 | OK | `GET …/501/historial` y `GET /entregas/601/historial` → 200 con una entrada `Creación`, `cambios: []`, `amartinezh` / `Ana Martínez` |
| CA-16-02 | OK | `PUT /ordenes-servicio/501` (fecha 20→27, material 1→2, anticipo 0→500) → `Edición` con exactamente esos tres campos y `Total` 1691.99 → 1923.98 |
| CA-16-03 | OK | `PUT /entregas/601` domicilio → sucursal y descuento 50 → `Edición` con tipo («A domicilio» → «En sucursal»), dirección (→ null), sucursal de entrega (null → «Sucursal Texcoco»), descuento y total 579.98 → 521.98 |
| CA-16-04 | OK | Repetir el `PUT` de la orden, de la entrega, de técnicos (`[1,3]` en otro orden) y del cliente con los mismos datos → 200 los cuatro y el historial sigue con 4 y 2 entradas |
| CA-16-05 | OK | `PUT …/tecnicos [3]` → `Técnicos` null → «Roberto Hernández»; `[3,1]` → «Roberto Hernández» → «Juan Pérez\nRoberto Hernández» |
| CA-16-06 | OK | TX-0021 cancelada; `PUT /clientes/801` (nombre y correo) → entrada `Cliente` en TX-0019, TX-0020 y TX-0022; `psql`: la 503 no tiene entradas aparte de su creación |
| CA-16-07 | OK | `PUT /clientes/801/direcciones/701` (calle y C.P.) → `Dirección` en TX-0019 y TX-0020; TX-0022 (ya en sucursal) no la recibe |
| CA-16-08 | OK | Orden de la más reciente a la más antigua (13, 10, 8, 7, 5, 1); TX-0001 → `200 []`; 999999 → 404 en las dos rutas; TX-0021 cancelada → 404; sin credenciales → 401 |
| CA-16-09 | OK | `PUT` con anticipo 99999 → 400 «El anticipo no puede ser mayor que el total (1691.99)» y el historial sigue con 6 entradas |
| CA-16-10 | OK | `./mvnw -q verify` 95/95; Swagger con las dos rutas (200, 400, 401, 403, 404, 500) y `HistorialDTO`/`CambioDTO`; Sonar 0 issues; Docker: health UP, 401 sin credenciales y entrada registrada. **Render** (tras el merge de la PR #27): `/v3/api-docs` publica las dos rutas; TX-0023 (orden 601) → `Creación` y `Edición` (fecha 20→22, anticipo 0→300) a las 17:51, hora de México, igual que el reloj; repetir el `PUT` no agrega entradas; el técnico `lramirezs` consulta con 200; sin credenciales 401; ya cancelada 404. |

Hallazgo al verificar (RN-16-09): la BD está en UTC y el `DEFAULT CURRENT_TIMESTAMP` toma la zona de la conexión (la de la JVM). En local salía en hora de México, pero en Render (JVM en UTC) se habría guardado con 6 horas de más. Ahora la aplicación pone la fecha con `America/Mexico_City`; comprobado con el backend local en `-Duser.timezone=UTC` y en Docker (contenedor en UTC): 17:35 y 17:37, hora de México. Los comprobantes (`archivos.fecha_subida`) tienen el mismo desfase desde antes; no se tocan en esta spec.

`psql`: las 14 entradas tienen `cambios` como arreglo JSONB. Bajas lógicas (204): órdenes 501 y 502 (la 503 ya estaba), entrega 601, dirección 701 y cliente 801. Sus entradas de historial se quedan en la tabla (la API no las borra, RN-16-06).

Render: bajas lógicas (204) de la orden 601, la dirección 801 y el cliente 901 (ZZ-prueba-7).
