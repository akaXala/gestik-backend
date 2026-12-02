# Plan 01 — Base de datos

## Archivos a crear / modificar
| Archivo | Acción |
|---|---|
| `db/gestik.sql` | Modificar (único archivo de código de esta spec) |
| `specs/01-base-datos/tasks.md` | Crear; se actualiza con los resultados |
| `specs/ROADMAP.md`, `spec.md` | Actualizar estado |

No se crean archivos de verificación en el repo: las consultas de cada CA van en `tasks.md` como evidencia. Los hashes se generan en el scratchpad (no se versiona nada de eso).

## Estructura final del script
Un solo archivo, en este orden:

1. **Cabecera psql:** si falta la variable `profesor_pwd`, `\echo` con instrucciones y `\quit` (antes de cualquier `DROP`).
2. **`DROP`:** `archivos` primero; sin `orden_detalles` ni `estatus_orden_enum`; `tipo_entrega_enum` al final.
3. **DDL:** igual que hoy, con los cambios de abajo.
4. **Índices y triggers:** sin cambios.
5. **DML:** catálogos, usuarios (hash), empleados, clientes, direcciones, órdenes, entregas.
6. **Ajustes de cálculo del DML:** `UPDATE` de `iva`/`total` de entregas y de `anticipo` (ver abajo).
7. **Rol `profesor`.**

## Modelo: cambios al esquema (RF-01-01 a 03)
Se editan los `CREATE TABLE` (el script reconstruye todo; no hay `ALTER`).

- `cliente` y `empleados`: `correo VARCHAR(120) CHECK (correo ~ '^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$')`, nullable.
- `orden_servicio`: `activo_orden BOOLEAN NOT NULL DEFAULT TRUE`. `formato_entrega`: `activo_entrega BOOLEAN NOT NULL DEFAULT TRUE`.
- `archivos`: tal cual CLAUDE.md §5.1.3, después de `formato_entrega` (referencia `orden_servicio`, `formato_entrega` y `empleados`). Sin índices extra (fuera de alcance).

## DML (RN-01-04 a RN-01-08)
**Regla técnica:** ningún `INSERT` fija una PK. Si se insertara un `id` explícito, el `SERIAL` quedaría atrás y la app chocaría con «duplicate key» en el primer `POST`. Los hijos encuentran a su padre con subconsulta por folio (`(SELECT id_orden FROM orden_servicio WHERE folio = 'TX-0001')`), que es determinista porque el script siempre parte de tablas vacías. Los catálogos y personal siguen usando los ids 1..n que ya usa el script (`empleados.id_usuario` 1..6).

**Clientes y direcciones (3 / 4):**
| Cliente | Teléfono | Direcciones |
|---|---|---|
| Carlos Ramírez Soto | 5512345678 | 2 (casa y oficina) |
| Laura Gómez Pineda (empresa «Restaurante La Palma») | 5587654321 | 1 |
| Miguel Ángel Torres Díaz | 5555123456 | 1 |

Correos `@example.com` (decidido por el usuario; los cambia a mano después). Empleados: `correo` para los 6 (`nombre.apellido@example.com`).

**Órdenes y entregas, en este orden de inserción** (el orden fija los folios, porque el contador es compartido por sucursal):
| Orden de inserción | Tipo | Responsable/vendedor (sucursal) | Cliente | Folio esperado | Notas |
|---|---|---|---|---|---|
| 1 | Servicio | Ana Martínez (TX) | Carlos | `TX-0001` | IVA 0.16 / 0.16; técnico 1; estatus Pagado |
| 2 | Servicio | María López (PL) | Laura | `PL-0001` | IVA 0 / 0; técnicos 5 y 6; estatus Anticipo |
| 3 | Servicio | Roberto Hernández (TX) | Miguel | `TX-0002` | IVA 0 / 0.16; técnico 1; estatus Sin pagar |
| 4 | Entrega `Domicilio` | Ana Martínez (TX) | Carlos | `TX-0003` | dirección de Carlos; Pagado |
| 5 | Entrega `Envio` | María López (PL) | Laura | `PL-0002` | con `costo_envio` > 0 y `descuento` > 0; Anticipo |
| 6 | Entrega `Sucursal` | Ana Martínez (TX) | Miguel | `TX-0004` | `id_sucursal_entrega` = Plutarco; Sin pagar |

Cada orden: ≥ 1 pantalla (tamaños del `CHECK`), ≥ 1 material (uno con `id_producto` del catálogo y otro de texto libre con `id_producto NULL`) y ≥ 1 soporte (valores del `CHECK`). Los precios de productos y soportes salen del catálogo de `productos`. Cada entrega: 2–3 renglones con productos del catálogo y su precio.

**Fechas fijas** (S6), también `fecha_creacion` y `fecha` (que de otro modo toman `CURRENT_DATE` y podrían romper `fecha_entrega >= fecha`): órdenes con instalación entre 2026-12-08 y 2026-12-12; entregas con `fecha` 2026-12-01 y `fecha_entrega` posterior.

**Montos calculados dentro del script (sin cálculo a mano):**
- `iva`/`total` de las entregas, tras cargar el detalle (el trigger ya dejó el `subtotal`):
  `UPDATE formato_entrega SET iva = ROUND((subtotal - descuento + costo_envio) * tasa_iva, 2);`
  y luego `SET total = subtotal - descuento + costo_envio + iva;` (misma fórmula de RN-IVA-entrega).
- `anticipo` según el estatus, en un `UPDATE` por tabla, también tras tener los totales: `Pagado` → `total`; `Anticipo` → `ROUND(total / 2, 2)`; `Sin pagar` → `0`. El `saldo` se regenera solo.

## Hashes BCrypt (RF-01-05)
- Generar 6 hashes con costo 10 y sal propia por usuario para la contraseña `1234abc` (S5) usando la librería `bcrypt` de Python en un entorno virtual **del scratchpad** (herramienta local, no es dependencia del proyecto). Alternativa si falla: `docker run httpd htpasswd -nbBC 10`.
- Pegar los 6 hashes en el `INSERT` de `usuarios`. Verificar cada uno con `bcrypt.checkpw` antes de confirmar.
- Si sale prefijo `$2b$` o `$2y$`, está bien: `BCryptPasswordEncoder` de Spring acepta `$2a$`, `$2b$` y `$2y$`.
- **No se usa `crypt()/gen_salt()` de pgcrypto en el script**: dejaría la contraseña en claro en el archivo y exigiría `CREATE EXTENSION`.

## Rol `profesor` (RF-01-07, RN-01-09)
Con meta-comandos de psql (la interpolación `:'var'` no funciona dentro de `DO $$ … $$`):

1. `SELECT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'profesor') AS existe \gset`
2. `\if :existe` → `ALTER ROLE profesor LOGIN PASSWORD :'profesor_pwd'` / `\else` → `CREATE ROLE profesor LOGIN PASSWORD :'profesor_pwd'` / `\endif`
3. `SELECT current_database() AS bd \gset` y `GRANT CONNECT ON DATABASE :"bd" TO profesor;`
4. `GRANT USAGE ON SCHEMA public TO profesor;` y `GRANT SELECT ON ALL TABLES IN SCHEMA public TO profesor;`

Los `GRANT` van al **final**: al recrear las tablas se pierden los permisos anteriores. Quien ejecute el script necesita psql ≥ 13 (se usan `\if` y `:{?var}`); el psql local es 18.

## Decisiones técnicas (y alternativas descartadas)
| Decisión | Alternativa descartada | Motivo |
|---|---|---|
| Columnas nuevas dentro de los `CREATE TABLE` | `ALTER TABLE` al final | El script reconstruye todo; un solo lugar por tabla |
| Padres localizados por folio con subconsulta | `id` explícitos en los `INSERT` | Los `id` explícitos desincronizan el `SERIAL` |
| `iva`/`total`/`anticipo` con `UPDATE` en SQL | Calcularlos a mano en los `VALUES` | Sin errores de cálculo y coherente con las reglas |
| Hashes pregenerados | `crypt()` de pgcrypto | Evita contraseñas en claro y una extensión |
| Variable `psql` para `profesor_pwd` | Contraseña en el script | Decidido por el usuario; cumple CLAUDE.md §7.1 |
| Ensayo previo en `postgres:15` con Docker | Ir directo a la nube | Detecta errores de sintaxis sin tocar la BD en la nube; **no** sustituye la verificación en Yugabyte |

## Riesgos
- **La BD `gestik` o el usuario de Aeon pueden no permitir `CREATE ROLE`.** Plan B: crear el rol desde la consola de Aeon y dejar solo los `GRANT` (se avisa al usuario antes de cambiar el script).
- **IP Allow List de Aeon** puede bloquear mi IP local; es un ajuste del usuario en la consola.
- **Yugabyte distinto de PostgreSQL:** triggers `AFTER … FOR EACH ROW` que actualizan la fila padre y columnas `GENERATED … STORED`. Se comprueba con CA-01-02, 07 y 08; si algo falla se corrige el script y se avisa.
- **`CREATE` sobre `public` heredado de `PUBLIC`:** en PG15 ya no existe, pero Yugabyte podría diferir. Si CA-01-13 falla en `CREATE TABLE`, se añade `REVOKE CREATE ON SCHEMA public FROM PUBLIC` y se vuelve a probar (se pide confirmación porque es un cambio en la nube).
- **Ejecutar el script borra datos.** Antes de la primera ejecución se inspecciona (solo lectura) lo que ya haya en `gestik`; si hay tablas con datos, se pregunta antes de seguir.
- **Re-ejecución (CA-01-15)** es destructiva: confirmación explícita antes.

## Verificación (cómo se comprueba cada CA)
Todas con `psql` a Yugabyte (`PGPASSWORD` tomado del `.env`, nunca impreso ni escrito en el repo).

| CA | Cómo |
|---|---|
| 01 | `psql -v ON_ERROR_STOP=1 -v profesor_pwd=… -f db/gestik.sql`; código de salida 0 |
| 02 | `SELECT version();` |
| 03 | `SELECT count(*) FROM information_schema.tables WHERE table_schema='public'` = 20; `SELECT to_regclass('orden_detalles')` nulo; `SELECT 1 FROM pg_type WHERE typname='estatus_orden_enum'` vacío |
| 04 | consulta a `information_schema.columns` por las 4 columnas, `is_nullable` y `column_default` |
| 05 | `UPDATE cliente SET correo='no-es-correo' WHERE id_cliente=1` falla (dentro de `BEGIN … ROLLBACK`) |
| 06 | `SELECT folio, …` de ambas tablas: formato, unicidad y prefijo = sucursal del empleado; coincide con la tabla de folios esperados |
| 07 | comparar `subtotal/iva/total` de cada orden contra `SUM` de las hijas y las tasas |
| 08 | comparar `subtotal` contra `SUM(importe)` y `iva/total` contra la fórmula |
| 09 | `GROUP BY tipo_entrega` |
| 10, 11, 14 | `INSERT` inválidos dentro de `BEGIN … ROLLBACK` y lectura del mensaje de error |
| 12 | `left(password_hash,4)`, `length = 60`; ninguno igual a `1234abc`; `checkpw` local de ≥ 1 hash |
| 13 | conectar como `profesor`: `SELECT` OK; `INSERT`, `UPDATE`, `DELETE` y `CREATE TABLE` fallan |
| 15 | reejecutar el script (con confirmación) y comparar conteos por tabla |
| 16 | `git grep` de `1234abc`, `PASSWORD '` y credenciales en `db/` |
