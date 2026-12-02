# Tareas 01 — Base de datos

Todas tocan solo `db/gestik.sql` salvo T11. Un commit por tarea.

- [ ] T01 Quitar `DROP TABLE orden_detalles` y `DROP TYPE estatus_orden_enum`; agregar `DROP TABLE IF EXISTS archivos` al inicio (RF-01-03, RF-01-04) → `chore(bd): limpiar DROP sobrantes y agregar el de archivos [spec-01]`
- [ ] T02 Columnas `correo` (cliente, empleados) y `activo_orden` / `activo_entrega` (RF-01-01, RF-01-02) → `feat(bd): correo y borrado lógico en órdenes y entregas [spec-01]`
- [ ] T03 Tabla `archivos` con `BYTEA` y `CHECK` de exclusividad (RF-01-03) → `feat(bd): tabla archivos para el módulo de archivos [spec-01]`
- [ ] T04 Generar 6 hashes BCrypt (scratchpad), verificarlos con `checkpw` y reemplazarlos en `usuarios` (RF-01-05, RN-01-10) → `feat(bd): contraseñas de usuarios como hash BCrypt [spec-01]`
- [ ] T05 DML: `correo` de los 6 empleados; 3 clientes con correo y 4 direcciones (RN-01-04, RN-01-07) → `feat(bd): datos de prueba de clientes, direcciones y empleados [spec-01]`
- [ ] T06 DML: 3 órdenes de servicio con pantallas, materiales, soportes y técnicos, sin folios a mano (RN-01-05) → `feat(bd): datos de prueba de órdenes de servicio [spec-01]`
- [ ] T07 DML: 3 entregas (Domicilio, Envio, Sucursal) con detalle, y `UPDATE` finales de `iva`, `total` y `anticipo` (RN-01-03, RN-01-06, RN-01-08) → `feat(bd): datos de prueba de entregas y ajuste de montos [spec-01]`
- [ ] T08 Cabecera que exige `profesor_pwd` y rol `profesor` de solo lectura con `\gset` / `\if` (RF-01-07, RN-01-09) → `feat(bd): rol profesor de solo lectura con contraseña por variable [spec-01]`
- [ ] T09 Ensayo local en `postgres:15` (Docker) con `ON_ERROR_STOP=1`; corregir lo que falle (RF-01-08) → `fix(bd): <lo corregido> [spec-01]` (solo si hubo cambios)
- [ ] T10 Inspección de solo lectura de `gestik` en Yugabyte; **confirmación del usuario** si hay tablas; ejecutar el script en la nube (RF-01-08, RF-01-09)
- [ ] T11 Verificar CA-01-01…CA-01-16 y registrar abajo el resultado; CA-01-15 solo con confirmación; estado de la spec → `Verificada` y actualizar `ROADMAP.md` → `docs(spec): verificación de la base de datos [spec-01]`

## Resultado de la verificación
| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-01-01 | | |
| CA-01-02 | | |
| CA-01-03 | | |
| CA-01-04 | | |
| CA-01-05 | | |
| CA-01-06 | | |
| CA-01-07 | | |
| CA-01-08 | | |
| CA-01-09 | | |
| CA-01-10 | | |
| CA-01-11 | | |
| CA-01-12 | | |
| CA-01-13 | | |
| CA-01-14 | | |
| CA-01-15 | | |
| CA-01-16 | | |
