# Tareas 02 — Fundación y primer deploy

Un commit por tarea; antes de cada commit, `./mvnw -q compile`.

- [ ] T01 Agregar `springdoc` 3.2.1 al `pom.xml`; mover la clase principal a `com.ipn.mx.GestikApplication` y su prueba a `com.ipn.mx` con `git mv` (RF-02-01, RF-02-02) → `chore(proyecto): paquete raíz com.ipn.mx y dependencia springdoc [spec-02]`
- [ ] T02 `MensajeResponse`, `ErrorResponse` y `ReglaNegocioException` en `utilerias` (RF-02-03, RF-02-04) → `feat(utilerias): respuestas comunes y excepción de reglas de negocio [spec-02]`
- [ ] T03 `GlobalExceptionHandler` con la tabla de excepciones; en 409/500 solo la primera línea del mensaje del driver (RF-02-05, RN-02-01, RN-02-03) → `feat(utilerias): manejador global de excepciones [spec-02]`
- [ ] T04 `application.properties` con variables de entorno, Actuator solo `health`, springdoc; `.env.example` con `PORT` y `RENDER_EXTERNAL_URL` (RF-02-07, RF-02-08, RF-02-09, RF-02-14) → `chore(config): propiedades por variables de entorno y actuator [spec-02]`
- [ ] T05 `OpenApiConfig` con info, contacto y servidores local/Render (RF-02-06) → `feat(config): configuración base de OpenAPI y Swagger UI [spec-02]`
- [ ] T06 Pruebas: `application-test.properties` y `GestikApplicationTests` sin BD; `GlobalExceptionHandlerTest` con controller de prueba (RF-02-10) → `test(utilerias): contexto sin BD y pruebas del manejador de errores [spec-02]`
- [ ] T07 `Dockerfile` multi-stage (Java 25, usuario sin privilegios, zona horaria, `MaxRAMPercentage=75`) y `.dockerignore` (RF-02-11, RF-02-12, RF-02-13) → `chore(deploy): Dockerfile multi-stage y dockerignore para Render [spec-02]`
- [ ] T08 Verificación local: CA-02-01 a CA-02-07 (`verify`, perfil `local`, `curl`) y registrar resultados
- [ ] T09 Verificación Docker: CA-02-08 y CA-02-09 y registrar resultados
- [ ] T10 **Pedir aprobación** y hacer merge de `spec/02-fundacion` a `main` + `git push` (Render despliega desde `main`)
- [ ] T11 🧑 Crear el servicio en Render, cargar variables y abrir la IP Allow List de Aeon (RF-02-15, RF-02-16; pasos en `plan.md`)
- [ ] T12 Verificar CA-02-10 a CA-02-14 en la URL pública, registrar resultados, estado `Verificada` y actualizar `ROADMAP.md` → `docs(spec): verificación de la fundación en Render [spec-02]`

## Resultado de la verificación
| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-02-01 | | |
| CA-02-02 | | |
| CA-02-03 | | |
| CA-02-04 | | |
| CA-02-05 | | |
| CA-02-06 | | |
| CA-02-07 | | |
| CA-02-08 | | |
| CA-02-09 | | |
| CA-02-10 | | |
| CA-02-11 | | |
| CA-02-12 | | |
| CA-02-13 | | |
| CA-02-14 | | |
