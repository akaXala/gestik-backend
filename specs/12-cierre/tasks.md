# Tareas 12 — Cierre
- [x] T01 README (RF-12-01) → `docs: README del proyecto [spec-12]`
- [x] T02 Accesos sin contraseñas (RF-12-02, RN-12-01) → `docs: guía de accesos [spec-12]`
- [x] T03 Swagger y limpieza (RF-12-03, 04)
- [x] T04 Sonar
- [x] T05 Verificar CA-12-01…06 y registrar el resultado
- [x] T06 PR, merge, Render y tag `v2.0-segundo-avance` (RF-12-05, CA-12-07), previa confirmación

## Resultado de la verificación
| CA | Resultado | Evidencia |
|---|---|---|
| CA-12-01 | OK | Clon limpio de la rama: `./mvnw -q verify` y `docker build` → exit 0; contenedor con `--env-file` → health 200 |
| CA-12-02 | OK | Los documentos no llevan contraseñas; ninguna de las 15 credenciales reales revisadas aparece en el historial de git. Swagger, health y repositorio → 200 |
| CA-12-03 | OK | `/v3/api-docs` de Render: 79 operaciones, todas con resumen, descripción, etiqueta, parámetros descritos, respuestas y 401. No hizo falta cambiar anotaciones |
| CA-12-04 | OK | Render con `profesor`: `/auth/me` y 18 `GET` de todos los módulos → 200; sin credenciales → 401; correo de prueba (al remitente configurado) → 202; el equipo confirmó que los correos llegaron |
| CA-12-05 | OK (privilegios) | Rol `profesor`: puede iniciar sesión, `SELECT` en 20/20 tablas, escritura en 0 y sin `CREATE`. No se probó el inicio de sesión: su contraseña no está en este equipo |
| CA-12-06 | OK | `verify` → exit 0; Sonar: 0 issues abiertos. El gate marca `ERROR` solo por cobertura, que se ignora |
| CA-12-07 | OK | PR #21 mergeada; el tag `v2.0-segundo-avance` se crea sobre `main` tras el merge de esta verificación |

**Sonar:** sin issues nuevos.
