# Spec 14 ⚡ — Reactivar empleados
**Estado:** Verificada · **Modo:** rápido · **Depende de:** specs 07 y 11 · Pedida por el equipo el 2026-12-09 (spec 03 del front).

# 1. Spec

## Objetivo
Que el administrador pueda ver a los empleados dados de baja y restaurarlos junto con su acceso. Sustituye a "reactivar registros" del fuera de alcance de la spec 07, solo para empleados.

## Requisitos funcionales
- RF-14-01: `GET /empleados/inactivos` DEBE devolver los empleados inactivos, ordenados por id, con la misma forma que `GET /empleados`.
- RF-14-02: `PATCH /empleados/{id}/reactivar` DEBE dejar activo al empleado y, si tiene usuario ligado, también al usuario. Si ya estaba activo, responde 200 sin cambios.
- RF-14-03: El empleado DEBE incluir además `idRol` y `nombreRol` de su usuario (nulos si no tiene), también en los inactivos, para mostrar su rol anterior. Es un campo añadido: no rompe a quien ya consume la API.

## Reglas de negocio
- RN-14-01: Ambos son solo para `Administrador`.
- RN-14-02: No se reactiva un empleado cuya sucursal está inactiva (400).
- RN-14-03: Deshace exactamente la baja de RN-07-04: la baja deja ligado al usuario, así que se recupera el mismo acceso con la misma contraseña y rol. Si el rol está inactivo, el usuario queda activo pero no puede entrar (RN-11-01), igual que hoy.

## Contrato de la API
| Método | Ruta | Respuesta OK | Errores |
|---|---|---|---|
| GET | `/empleados/inactivos` | 200 lista de empleado | 401 · 403 |
| PATCH | `/empleados/{id}/reactivar` | 200 `MensajeResponse` con el empleado | 400 · 401 · 403 · 404 |

## Criterios de aceptación
- CA-14-01: Tras `DELETE /empleados/{id}`, el empleado sale en `/empleados/inactivos` y no en `/empleados`.
- CA-14-02: Tras reactivar, vuelve a `/empleados` con su `idUsuario`, su usuario vuelve a `/usuarios` y puede iniciar sesión (`/auth/me` 200) con su contraseña de antes.
- CA-14-03: Reactivar un id inexistente responde 404.
- CA-14-04: Un vendedor recibe 403 en ambos.

## Fuera de alcance
Reactivar usuarios sueltos (dados de baja con `DELETE /usuarios/{id}`, que los desliga del empleado), sucursales, roles y clientes.

# 2. Plan
Igual que la spec 13: un método en el repositorio (`findByActivoEmpleadoFalse` con su `EntityGraph`), dos en el servicio, dos endpoints con Swagger y una regla en `SecurityConfig` para `/empleados/inactivos` antes del permiso general de `GET` (el `PATCH` ya cae en `anyRequest` de administrador). Casos nuevos en `SecurityConfigTest`. `EmpleadoDTO` suma `idRol` y `nombreRol`, y los listados cargan `usuario.rol` en la misma consulta. Sin cambios de base de datos.

# 3. Tareas
- [x] T01 Listar inactivos y reactivar, con permisos y su prueba → `feat(empleado): listar y reactivar empleados dados de baja [spec-14]`
- [x] T02 Verificar CA-14-01…04 y registrar el resultado

## Resultado de la verificación
Render tras el merge de la PR #24 (2026-12-09), usado desde la pantalla de personal del front (spec 03).

| CA | Resultado | Evidencia |
|---|---|---|
| CA-14-01 | OK | «Desactivar» en el front (`DELETE`): el trabajador pasa a la lista de `/empleados/inactivos` con su rol anterior y sale de `/empleados` |
| CA-14-02 | OK | «Activar» (`PATCH …/reactivar`): vuelve a `/empleados` con su `idUsuario` e inicia sesión con su contraseña de antes |
| CA-14-03 | OK (prueba automática) | `SecurityConfigTest`: administrador con id inexistente → 404; no se probó contra Render |
| CA-14-04 | OK (prueba automática) | `SecurityConfigTest`: vendedor → 403 en ambos; no se probó contra Render |

`./mvnw -q verify` sin errores (JDK 25). Sonar y Docker no se corrieron.
