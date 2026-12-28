# ADR 0008: Errores de la API en JSON

- **Estado:** Implementado, a revisar por el equipo
- **Fecha:** 2026-12-28

## Contexto

Los errores salían como páginas HTML de Tomcat o texto plano, y muchos casos esperables daban 500. `@Valid` no hacía nada porque faltaba una dependencia.

## Decisión

- `Rest/Errores` convierte toda excepción en `{"error": "..."}`.
- 400 para datos inválidos, 404 si no existe, 409 para duplicados o registros en uso.
- `jersey-bean-validation` activa las validaciones de los DTOs.
- El detalle de un 500 va al log, no al cliente.

## Alternativas

- Armar la respuesta de error en cada recurso: repetitivo y desparejo.

## Consecuencias

- El front puede mostrar directamente el mensaje de `error`.
- Los servicios informan errores con excepciones de JAX-RS.
