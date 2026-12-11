# ROADMAP — GESTIK Backend

> Lo mantiene Claude. Estados: `Borrador` → `Aprobada` → `En implementación` → `Implementada` → `Verificada`.
> ⚡ = modo rápido (spec, plan y tareas en un solo `spec.md`, una sola aprobación).
> **Entrega:** viernes 4 de diciembre de 2026, 18:00 (código congelado al mediodía).

| ID | Spec | Contenido | Rúbrica | Modo | Rama | Estado |
|---|---|---|---|---|---|---|
| 01 | [base-datos](01-base-datos/spec.md) | Ajustes a `db/gestik.sql`, ejecución en Yugabyte, triggers y rol `profesor` | BD 10, SQL 5 | Completo | `spec/01-base-datos` | Verificada |
| 02 | [fundacion](02-fundacion/spec.md) | Proyecto base, `utilerias`, OpenAPI, perfiles, Dockerfile, deploy en Render con `/actuator/health` | Deploy 15 | Completo | `spec/02-fundacion` | Verificada |
| 03 | correo | `EmailService` SMTP, plantillas, eventos `@Async`, `POST /notificaciones/prueba`; validar puerto 2525 desde Render | Correo 10 | Completo | `spec/03-correo` | Verificada |
| 04 | catalogos | CRUD de sucursales, métodos de pago, medios de contacto, estatus de pago, disponibilidades y roles | CRUD | ⚡ | `spec/04-catalogos` | Verificada |
| 05 | productos | CRUD de categorías y productos, filtro `?categoria=` | CRUD | ⚡ | `spec/05-productos` | Verificada |
| 06 | [clientes](06-clientes/spec.md) | CRUD de clientes y direcciones anidadas, búsqueda `?telefono=` | CRUD | Completo | `spec/06-clientes` | Verificada |
| 07 | [personal](07-personal/spec.md) | CRUD de empleados y usuarios (BCrypt, el hash nunca se expone) | CRUD | Completo | `spec/07-personal` | Verificada |
| 08 | [ordenes-servicio](08-ordenes-servicio/spec.md) | CRUD de la orden con pantallas, materiales y soportes; `PUT /{id}/tecnicos`; eventos de correo | CRUD, Correo | Completo | `spec/08-ordenes-servicio` | Verificada |
| 09 | [entregas](09-entregas/spec.md) | CRUD del formato de entrega con detalle, IVA y total, reglas por tipo, evento de correo | CRUD, Correo | Completo | `spec/09-entregas` | Verificada |
| 10 | [archivos](10-archivos/spec.md) | Subida multipart, magic bytes, SHA-256, `BYTEA`, descarga y listado | Archivos 10 | Completo | `spec/10-archivos` | Verificada |
| 11 | [seguridad](11-seguridad/spec.md) | HTTP Basic + BCrypt + roles + `/auth/me` | Extra | Completo | `spec/11-seguridad` | Verificada |
| 12 | [cierre](12-cierre/spec.md) | README, `docs/ACCESOS.md`, Swagger completo, limpieza y tag `v2.0-segundo-avance` | Código y accesos 10, Calidad 5 | Completo | `spec/12-cierre` | Verificada |
| 13 | [reactivar-productos](13-reactivar-productos/spec.md) | Listar y restaurar productos dados de baja | Extra | ⚡ | `spec/13-reactivar-productos` | Implementada |
| 14 | [reactivar-empleados](14-reactivar-empleados/spec.md) | Listar y restaurar empleados dados de baja, con su usuario | Extra | ⚡ | `spec/14-reactivar-empleados` | Verificada |
| 15 | [usuario-disponible](15-usuario-disponible/spec.md) | Consultar si un nombre de usuario está libre antes de dar de alta | Extra | ⚡ | `spec/15-usuario-disponible` | Verificada |
| 16 | [historial-cambios](16-historial-cambios/spec.md) | Registrar y consultar quién cambió qué y cuándo en cada folio | Extra | Completo | `spec/16-historial-cambios` | Verificada |
| 17 | [estatus-folios](17-estatus-folios/spec.md) | Estatus calculado de órdenes y entregas (Pendiente, Completada, Cancelada) y listados de cancelados para el dashboard | Extra | ⚡ | `spec/17-estatus-folios` | Verificada |
| 18 | [hora-comprobantes](18-hora-comprobantes/spec.md) | Hora de subida de los comprobantes en hora de México (Render la guardaba en UTC) | Extra | ⚡ | `spec/18-hora-comprobantes` | En implementación |

## Notas
- Prioridad: primero lo que da puntos de rúbrica; los extras solo con aprobación explícita (CLAUDE.md §2.5).
- Las tablas hijas no tienen controller propio: se manejan por su padre.
