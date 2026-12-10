# Tareas 16 — Historial de cambios de los folios
- [x] T01 Tabla `historial_folio` en `db/gestik.sql` y creada en Yugabyte (`CREATE TABLE`, índices y `GRANT SELECT` al rol `profesor`) → `feat(bd): tabla del historial de folios [spec-16]`
- [ ] T02 Módulo `historial`: entidad, conversor JSONB, repositorio, DTOs, `ComparadorFolio` y `HistorialService`, con pruebas (RF-16-01…06, RN-16-01…05) → `feat(historial): registrar cambios de los folios [spec-16]`
- [ ] T03 Registrar `Creación`, `Edición` y `Técnicos` en órdenes y entregas, con pruebas (RF-16-01…03) → `feat(historial): registrar altas, ediciones y técnicos [spec-16]`
- [ ] T04 Registrar `Cliente` y `Dirección` en los folios activos afectados (RF-16-04, 05) → `feat(historial): registrar correcciones de cliente y dirección [spec-16]`
- [ ] T05 `GET /ordenes-servicio/{id}/historial` y `GET /entregas/{id}/historial` con Swagger y caso de seguridad (RF-16-06, RN-16-07) → `feat(historial): consultar el historial de un folio [spec-16]`
- [ ] T06 Sonar: 0 issues abiertos y Quality Gate OK
- [ ] T07 Verificar CA-16-01…10 (local, Docker y Render tras el merge), registrar el resultado y dar de baja los datos de prueba

## Resultado de la verificación
| CA | Resultado | Evidencia |
|----|-----------|-----------|
