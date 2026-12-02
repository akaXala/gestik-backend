# Tareas 01 — Base de datos

Todas tocan solo `db/gestik.sql` salvo T11. Un commit por tarea.

- [x] T01 Quitar `DROP TABLE orden_detalles` y `DROP TYPE estatus_orden_enum`; agregar `DROP TABLE IF EXISTS archivos` al inicio (RF-01-03, RF-01-04) → `chore(bd): limpiar DROP sobrantes y agregar el de archivos [spec-01]`
- [x] T02 Columnas `correo` (cliente, empleados) y `activo_orden` / `activo_entrega` (RF-01-01, RF-01-02) → `feat(bd): correo y borrado lógico en órdenes y entregas [spec-01]`
- [x] T03 Tabla `archivos` con `BYTEA` y `CHECK` de exclusividad (RF-01-03) → `feat(bd): tabla archivos para el módulo de archivos [spec-01]`
- [x] T04 Generar 6 hashes BCrypt (scratchpad), verificarlos con `checkpw` y reemplazarlos en `usuarios` (RF-01-05, RN-01-10) → `feat(bd): contraseñas de usuarios como hash BCrypt [spec-01]`
- [x] T05 DML: `correo` de los 6 empleados; 3 clientes con correo y 4 direcciones (RN-01-04, RN-01-07) → `feat(bd): datos de prueba de clientes, direcciones y empleados [spec-01]`
- [x] T06 DML: 3 órdenes de servicio con pantallas, materiales, soportes y técnicos, sin folios a mano (RN-01-05) → `feat(bd): datos de prueba de órdenes de servicio [spec-01]`
- [x] T07 DML: 3 entregas (Domicilio, Envio, Sucursal) con detalle, y `UPDATE` finales de `iva`, `total` y `anticipo` (RN-01-03, RN-01-06, RN-01-08) → `feat(bd): datos de prueba de entregas y ajuste de montos [spec-01]`
- [x] T08 Cabecera que exige `profesor_pwd` y rol `profesor` de solo lectura con `\gset` / `\if` (RF-01-07, RN-01-09) → `feat(bd): rol profesor de solo lectura con contraseña por variable [spec-01]`
- [ ] ~~T09 Ensayo local en `postgres:15` (Docker)~~ **Omitida:** Docker Desktop no estaba corriendo. Se compensó inspeccionando la nube en solo lectura y ejecutando sobre una BD vacía (sin datos que perder).
- [x] T10 Inspección de solo lectura de `gestik` (0 tablas, `admin` con `CREATEROLE`) y ejecución del script en Yugabyte, exit 0 (RF-01-08, RF-01-09)
- [ ] T11 Verificar CA-01-01…CA-01-16; **pendiente CA-01-15** (reejecución destructiva: falta confirmación del usuario); luego estado `Verificada`, `ROADMAP.md` y commit `docs(spec): verificación de la base de datos [spec-01]`

## Resultado de la verificación
Contra YugabyteDB Aeon (`PostgreSQL 15.12-YB-2026.1.3.1`), usuario `admin`, BD `gestik`, 2026-12-01.

| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-01-01 | OK | `psql -v ON_ERROR_STOP=1 -v profesor_pwd=… -f db/gestik.sql` → exit 0; 20 `CREATE TABLE` |
| CA-01-02 | OK | `SELECT version()` → `PostgreSQL 15.12-YB-2026.1.3.1-b0 on aarch64-unknown-linux-gnu` |
| CA-01-03 | OK | 20 tablas en `public`; `to_regclass('orden_detalles')` nulo; tipo `estatus_orden_enum`: 0 |
| CA-01-04 | OK | `cliente.correo` y `empleados.correo` YES/sin default; `activo_orden` y `activo_entrega` NO/`true` |
| CA-01-05 | OK | `ERROR: … violates check constraint "cliente_correo_check"` (con `ROLLBACK`) |
| CA-01-06 | OK | 6 folios únicos y con formato válido: `TX-0001`, `PL-0001`, `TX-0002`, `TX-0003`, `PL-0002`, `TX-0004`; el prefijo coincide con la sucursal del empleado; son los esperados en el plan |
| CA-01-07 | OK | 3 órdenes; `dif_subtotal`, `dif_total` y `dif_saldo` = 0.00 (p. ej. `TX-0001`: subtotal 2589.97, IVA 366.40, total 2956.37) |
| CA-01-08 | OK | 3 entregas; `dif_subtotal`, `dif_iva` y `dif_total` = 0.00 (p. ej. `PL-0002`: 1349.97 − 100 + 250 → IVA 240.00, total 1739.97) |
| CA-01-09 | OK | `Domicilio` 1, `Envio` 1, `Sucursal` 1 |
| CA-01-10 | OK | `ERROR: La dirección 3 no pertenece al cliente 1` en orden y en entrega |
| CA-01-11 | OK | `ERROR: El empleado 7 no tiene sucursal asignada; no se puede generar el folio` |
| CA-01-12 | OK | 6 usuarios con prefijo `$2b$10$` y largo 60; `bcrypt.checkpw('1234abc', hash)` = True para los 6 leídos de la nube |
| CA-01-13 | OK | `profesor`: `SELECT` funciona; `INSERT`/`UPDATE`/`DELETE` → `permission denied for table …`; `CREATE TABLE` → `permission denied for schema public` |
| CA-01-14 | OK | Ambos nulos y ambos informados → `violates check constraint "archivos_check"` |
| CA-01-15 | **Pendiente** | Requiere confirmación del usuario (reejecutar el script borra y recrea todo en la nube) |
| CA-01-16 | OK | `git grep` en `db/`: sin contraseñas ni credenciales (solo el nombre de la variable `profesor_pwd`). `1234abc` aparece solo en las specs, como contraseña de prueba documentada (S5) |
| Extra | OK | Sin la variable, el script imprime el aviso y sale antes de los `DROP` (probado con las 13 primeras líneas contra la nube) |

## Observaciones
- Los `SERIAL` quedan en `last_value = 100` (Yugabyte reserva bloques de 100 ids por sesión): la app recibirá ids altos (≈101) en el primer `POST`; no hay colisión con los ids 1–3 de los datos de prueba.
- Los ids de los datos de prueba (empleados 1–6, direcciones 1–4) dependen de ejecutar el script en una sola sesión sobre tablas vacías, como siempre se hace con `-f`.
