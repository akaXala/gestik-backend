# Spec 15 ⚡ — Consultar si un nombre de usuario está disponible
**Estado:** Verificada · **Modo:** rápido · **Depende de:** specs 07 y 11 · Pedida por el equipo el 2026-12-09 (spec 03 del front).

# 1. Spec

## Objetivo
Que el front sepa, antes de escribir nada, si un nombre de usuario ya está ocupado. Así el alta de un trabajador (empleado + usuario) no deja registros a medias cuando el nombre está repetido.

## Requisitos funcionales
- RF-15-01: `GET /usuarios/disponible?nombreUsuario={nombre}` DEBE responder 200 `{"disponible": true|false}`.
- RF-15-02: Un nombre ocupado por un usuario **activo o inactivo** responde `false`, igual que el 409 de RF-07-07.

## Reglas de negocio
- RN-15-01: Solo para `Administrador`; ya lo cubre la regla de `/usuarios/**`.
- RN-15-02: La comparación es exacta, la misma que hace el `UNIQUE` de la base de datos.
- RN-15-03: Sin `nombreUsuario` o vacío → 400.

## Contrato de la API
| Método | Ruta | Respuesta OK | Errores |
|---|---|---|---|
| GET | `/usuarios/disponible?nombreUsuario=` | 200 `{disponible}` | 400 · 401 · 403 |

## Criterios de aceptación
- CA-15-01: Con un nombre existente activo responde `false`; con uno dado de baja, `false`; con uno nuevo, `true`.
- CA-15-02: Sin el parámetro responde 400.
- CA-15-03: Un vendedor recibe 403.

## Fuera de alcance
Reservar el nombre: entre la consulta y el `POST` otro administrador podría tomarlo; en ese caso el `POST /usuarios` sigue respondiendo 409.

# 2. Plan
`existsByNombreUsuario` en el repositorio, un método en el servicio, un endpoint con Swagger en `UsuarioController` (declarado antes de `/usuarios/{id}`) y un `record DisponibilidadDTO(boolean disponible)`. Casos nuevos en `SecurityConfigTest`. Sin cambios de base de datos.

# 3. Tareas
- [x] T01 Endpoint de disponibilidad con su prueba → `feat(usuario): consultar si un nombre de usuario está disponible [spec-15]`
- [x] T02 Verificar CA-15-01…03 y registrar el resultado

## Resultado de la verificación
Render tras el merge de la PR #25 (2026-12-09), usado desde el alta de personal del front (spec 03).

| CA | Resultado | Evidencia |
|---|---|---|
| CA-15-01 | OK | Front: un usuario repetido activo y uno dado de baja dan `false` (no se crea nada); uno nuevo da `true` y el alta sigue |
| CA-15-02 | OK (prueba automática) | `UsuarioServiceImplTest`: vacío o nulo → `ReglaNegocioException` (400); no se probó contra Render |
| CA-15-03 | OK (prueba automática) | `SecurityConfigTest`: vendedor → 403; no se probó contra Render |

`./mvnw -q verify` sin errores (JDK 25). Sonar y Docker no se corrieron.
