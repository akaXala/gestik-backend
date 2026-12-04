# Plan 12 — Cierre
## Archivos a crear / modificar
- Nuevos: `README.md`, `docs/ACCESOS.md`.
- `db/gestik.sql`: solo el comentario de contraseñas (apuntaba a un documento que no las contendrá).
- `pom.xml`: descripción del proyecto.
## Modelo, DTOs y lógica
Sin cambios.
## Decisiones técnicas
- Swagger: se comprueba `/v3/api-docs` con un script temporal; solo se anota lo que falte.
- Contraseñas fuera del repo (S1); se revisa el historial de git buscando las reales.
## Riesgos
- Volver a ejecutar `db/gestik.sql` borra el usuario `profesor` de la aplicación y restablece las contraseñas sembradas. Se advierte en `docs/ACCESOS.md`.
## Verificación
| CA | Cómo |
|---|---|
| 01 | Clon limpio: `./mvnw -q verify`, `docker build`, `docker run` y health |
| 02 | Buscar las contraseñas reales en ambos documentos y pedir sus URLs |
| 03 | Script sobre `/v3/api-docs` |
| 04 | HTTP contra Render con `profesor` |
| 05 | Privilegios del rol en la BD |
| 06 | `verify` y análisis de Sonar |
| 07 | `git ls-remote --tags` |
