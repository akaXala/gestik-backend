# Tareas 07 — Personal: empleados y usuarios

Un commit por tarea; antes de cada commit, `./mvnw -q verify`. Sin `Co-Authored-By`. Rama `spec/07-personal`.

- [x] T01 Dependencia `spring-security-crypto`, `PasswordConfig` y apagar el registro de excepciones resueltas (RF-07-04, RN-07-07) → `chore(config): codificador BCrypt y sin valores rechazados en el log [spec-07]`
- [ ] T02 Entidades `Usuario` y `Empleado`, repositorios y `@MockitoBean` (RF-07-02, RF-07-03) → `feat(personal): entidades y repositorios de usuarios y empleados [spec-07]`
- [ ] T03 CRUD de usuarios con Swagger y `UsuarioServiceImplTest` (RF-07-01, 02, 04…08, RN-07-01, 02, 05) → `feat(usuario): CRUD de usuarios con contraseña cifrada [spec-07]`
- [ ] T04 CRUD de empleados con Swagger (RF-07-01, 03, 05, 06, 08, RN-07-02…04, 06) → `feat(empleado): CRUD de empleados ligados a su usuario [spec-07]`
- [ ] T05 Verificar CA-07-01…10 en local, limpiar filas de prueba y registrar resultados
- [ ] T06 Verificación Docker (CA-07-11) → `docs(spec): verificación local y Docker del personal [spec-07]`
- [ ] T07 Push de la rama y Pull Request a `main`; **pedir confirmación** antes de mergear
- [ ] T08 Verificar CA-07-12 en Render, estado `Verificada` y `ROADMAP.md` (rama corta + PR) → `docs(spec): verificación del personal en Render [spec-07]`

## Resultado de la verificación
| CA | Resultado | Evidencia (comando / respuesta) |
|---|---|---|
