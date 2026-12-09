# Spec 13 ⚡ — Reactivar productos
**Estado:** En implementación · **Modo:** rápido · **Depende de:** specs 05 y 11 · Pedida por el equipo el 2026-12-09.

# 1. Spec

## Objetivo
Que el administrador pueda ver los productos dados de baja y restaurarlos desde el front. Sustituye a RN-05-05 solo para productos.

## Requisitos funcionales
- RF-13-01: `GET /productos/inactivos` DEBE devolver los productos inactivos, ordenados por id, con la misma forma que `GET /productos`.
- RF-13-02: `PATCH /productos/{id}/reactivar` DEBE dejar el producto activo. Si ya lo estaba, responde 200 sin cambios.

## Reglas de negocio
- RN-13-01: Ambos son solo para `Administrador`.
- RN-13-02: No se reactiva un producto cuya categoría está inactiva (400).

## Contrato de la API
| Método | Ruta | Respuesta OK | Errores |
|---|---|---|---|
| GET | `/productos/inactivos` | 200 lista de producto | 401 · 403 |
| PATCH | `/productos/{id}/reactivar` | 200 `MensajeResponse` | 400 · 401 · 403 · 404 |

## Criterios de aceptación
- CA-13-01: Tras `DELETE`, el producto aparece en `/productos/inactivos` y no en `/productos`.
- CA-13-02: Tras reactivar, vuelve a `/productos` y sale de `/productos/inactivos`.
- CA-13-03: Reactivar un id inexistente responde 404.
- CA-13-04: Un vendedor recibe 403 en ambos.

## Fuera de alcance
Reactivar otros registros (categorías, empleados, usuarios, clientes).

# 2. Plan
Un método en el repositorio, dos en el servicio, dos endpoints y una regla en `SecurityConfig` antes del permiso general de `GET`. Sin cambios de base de datos.

# 3. Tareas
- [x] T01 Listar inactivos y reactivar, con permisos y su prueba → `feat(producto): listar y reactivar productos dados de baja [spec-13]`
- [ ] T02 Verificar CA-13-01…04 y registrar el resultado

## Resultado de la verificación
| CA | Resultado | Evidencia |
|---|---|---|
