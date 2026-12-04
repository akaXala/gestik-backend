# Spec 12 — Cierre y entrega
**Estado:** En implementación · **Rúbrica:** Código fuente y accesos (10), Calidad y Git (5), Swagger (10), Despliegue (15) · **Depende de:** Specs 01 a 11

## Objetivo
Dejar el repositorio y la URL pública listos para que el profesor los revise y pruebe sin ayuda del equipo, y marcar la versión entregada.

## Historias de usuario
- Como profesor quiero saber en minutos dónde está la API, cómo entrar y cómo probarla.
- Como integrante del equipo quiero poder levantar el proyecto desde cero siguiendo el README.

## Requisitos funcionales
- RF-12-01: El repositorio DEBE tener un `README.md` con: descripción, equipo, stack (Java 25), URLs públicas (API, Swagger, health), cómo ejecutar en local y con Docker, variables de entorno (solo nombres), script SQL, resumen de módulos y roles, y el aviso de que Render tarda ~1 min en despertar.
- RF-12-02: `docs/ACCESOS.md` DEBE explicar cómo acceder (repo, Swagger y *Authorize*, usuario `profesor` de la app, rol `profesor` de la BD, correo de prueba), **sin ninguna contraseña**.
- RF-12-03: Todos los endpoints de `/api/v1/**` DEBEN tener resumen, parámetros y respuestas documentados; sus ejemplos DEBEN ser válidos contra los datos reales.
- RF-12-04: El repositorio NO DEBE tener secretos, archivos sobrantes, `System.out`, código comentado muerto ni `TODO` sin dueño.
- RF-12-05: La versión entregada DEBE quedar en `main`, desplegada en Render y marcada con el tag `v2.0-segundo-avance`.

## Reglas de negocio
- RN-12-01: Ninguna contraseña llega al repositorio; se entregan aparte, desde `docs/accesos.local.md`.
- RN-12-02: El cierre no cambia comportamiento de la API ni el esquema; solo documentación, anotaciones de Swagger y limpieza.

## Contrato de la API
Sin endpoints nuevos ni cambios.

## Criterios de aceptación
- CA-12-01: Siguiendo solo el README en un clon limpio, la app compila y la imagen Docker arranca y responde `/actuator/health` → 200.
- CA-12-02: `README.md` y `docs/ACCESOS.md` no contienen contraseñas ni claves; sus URLs responden.
- CA-12-03: Revisando `/v3/api-docs`, no hay operación sin resumen ni respuestas documentadas.
- CA-12-04: En la URL de Render, con el usuario `profesor`, funcionan `/auth/me`, un `GET` por módulo y el correo de prueba.
- CA-12-05: Las credenciales del rol `profesor` de la BD permiten `SELECT` y rechazan escrituras.
- CA-12-06: `./mvnw -q verify` pasa y Sonar local queda con 0 issues abiertos.
- CA-12-07: El tag `v2.0-segundo-avance` existe en `origin` y apunta a `main`.

## Fuera de alcance
Informe PDF (lo hace el equipo), funciones nuevas, más pruebas y cualquier extra.

## Supuestos y preguntas abiertas
- S1: Las contraseñas (usuario `profesor` de la app, rol `profesor` de la BD) las entrega el equipo al profesor por fuera del repo, por ejemplo dentro del informe PDF o en la plataforma de la materia.
- S2: `CLAUDE.md` sigue fuera del repo.
- S3: El tag se crea tras el merge de la PR, previa confirmación.
- S4: El usuario aprobó la spec y pidió implementarla; el plan y las tareas se escribieron sin una pausa de aprobación aparte.
