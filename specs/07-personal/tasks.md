# Tareas 07 — Personal: empleados y usuarios

Un commit por tarea; antes de cada commit, `./mvnw -q verify`. Sin `Co-Authored-By`. Rama `spec/07-personal`.

- [x] T01 Dependencia `spring-security-crypto`, `PasswordConfig` y apagar el registro de excepciones resueltas (RF-07-04, RN-07-07) → `chore(config): codificador BCrypt y sin valores rechazados en el log [spec-07]`
- [x] T02 Entidades `Usuario` y `Empleado`, repositorios y `@MockitoBean` (RF-07-02, RF-07-03) → `feat(personal): entidades y repositorios de usuarios y empleados [spec-07]`
- [x] T03 CRUD de usuarios con Swagger y `UsuarioServiceImplTest` (RF-07-01, 02, 04…08, RN-07-01, 02, 05) → `feat(usuario): CRUD de usuarios con contraseña cifrada [spec-07]`
- [x] T04 CRUD de empleados con Swagger (RF-07-01, 03, 05, 06, 08, RN-07-02…04, 06) → `feat(empleado): CRUD de empleados ligados a su usuario [spec-07]`
- [x] T05 Verificar CA-07-01…10 en local, limpiar filas de prueba y registrar resultados
- [x] T06 Verificación Docker (CA-07-11) → `docs(spec): verificación local y Docker del personal [spec-07]`
- [x] T07 Push de la rama y Pull Request a `main`; **pedir confirmación** antes de mergear
- [x] T08 Verificar CA-07-12 en Render, estado `Verificada` y `ROADMAP.md` (rama corta + PR) → `docs(spec): verificación del personal en Render [spec-07]`

## Resultado de la verificación
| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
| CA-07-01 | OK | `./mvnw -q verify` sin variables ni BD → exit 0; `UsuarioServiceImplTest` 3 pruebas, 0 fallos |
| CA-07-02 | OK | `GET /usuarios` y `/empleados` → ids 1…6; usuario solo con `idUsuario`, `nombreUsuario`, `idRol`, `nombreRol` |
| CA-07-03 | OK | `POST` → 201; `psql`: hash `$2a$10$`, 60 caracteres; 11 casos inválidos, 72 bytes, rol 9999 y JSON roto → 400; nombre repetido → 409 sin la fila del driver |
| CA-07-04 | OK | `PUT` sin `password` conserva el hash; con ella cambia; contraseñas inválidas → 400 y nombre ajeno → 409 sin tocar el hash |
| CA-07-05 | OK | `POST`/`PUT` con y sin usuario; sucursal inexistente o inactiva, usuario inexistente, inactivo o de otro empleado → 400; omitir `idUsuario` desliga |
| CA-07-06 | OK | `DELETE /empleados/{id}` → 204; empleado y usuario → 404 |
| CA-07-07 | OK | `DELETE /usuarios/{id}` → 204; el empleado sigue activo con `idUsuario` nulo y admite otro |
| CA-07-08 | OK | En el log local: 0 coincidencias de las contraseñas válidas y rechazadas, `$2a$`, `$2b$`, «Resolved [» y «rejected value» (con 43 líneas del handler global) |
| CA-07-09 | OK | `/v3/api-docs`: «Usuarios» y «Empleados» con 5 operaciones y errores con ejemplo; los ejemplos de `POST`/`PUT` funcionan (con prefijo de prueba) |
| CA-07-10 | OK | `psql`: borrados 3 empleados, 4 usuarios y 1 sucursal de prueba; las filas de usuarios y empleados son idénticas a las de antes (md5) y quedan 2 sucursales |
| CA-07-11 | OK | `docker build` → exit 0; contenedor `UP`, `GET /empleados` → 6; 3 `POST` inválidos → 400 y 0 contraseñas en `docker logs` |
| CA-07-12 | OK | Render, tras el merge de #8 (auto-deploy en ~206 s): health `UP`; 6 usuarios y 6 empleados; `POST` usuario (id 201) → `POST` empleado ligado (id 201) → `DELETE` empleado 204 → empleado y usuario 404; contraseña corta → 400; hash `$2a$10$` de 60; filas de prueba borradas con `psql` y datos idénticos a antes (md5). Swagger: «Usuarios» y «Empleados» con 5 operaciones. No se revisaron los logs de Render |

CA-07-02…07, 09 y los listados finales: 152 comprobaciones HTTP automáticas contra el perfil `local`, sin fallos. Cambio fuera de las tareas: `fix(empleado)` para que el ejemplo de Swagger no incluya `idUsuario`.
