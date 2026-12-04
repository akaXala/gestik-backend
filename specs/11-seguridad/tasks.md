# Tareas 11 — Seguridad
- [x] T01 Autenticación Basic, matriz por rol, 401/403 y prueba de la matriz (RF-11-01, 02, 04, 05, 07)
- [x] T02 `GET /auth/me` y Swagger con *Authorize*, 401 y 403 (RF-11-03, 06)
- [x] T03 Sonar
- [x] T04 Verificar CA-11-01…10 y registrar el resultado

## Resultado de la verificación
| CA | Resultado | Evidencia |
|---|---|---|
| CA-11-01 a 07 | OK | Perfil `local`: comprobaciones HTTP con los tres roles, el usuario del profesor y un usuario dado de baja; sin fallos |
| CA-11-08 | OK | `/v3/api-docs`: esquema `basic` y 401/403 en las operaciones. El usuario confirmó que funciona y descartó la prueba aparte de *Authorize* |
| CA-11-09 | OK | Con el usuario `profesor`: orden creada y técnico asignado; log «Correo enviado» a ambas direcciones reales. El log no contiene contraseñas |
| CA-11-10 | OK | `./mvnw -q verify`; `docker build` y `docker run`: health y Swagger 200, API 401 sin credenciales y 200 autenticado |

**Sonar:** 1 issue aceptado (`java:S4502`, CSRF apagado: API sin estado, sin cookies ni `WWW-Authenticate`); 0 abiertos. La cobertura se ignora.

**Contraseñas:** las de prueba de los 6 usuarios sembrados se cambiaron en la BD por aleatorias (la anterior → 401). Volver a ejecutar `db/gestik.sql` las restablece.
