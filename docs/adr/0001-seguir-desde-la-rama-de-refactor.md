# ADR 0001: Seguir desde la rama de refactor

- **Estado:** Aceptado
- **Fecha:** 2026-12-28

## Contexto

`main` es lo último entregado (julio de 2025). `refactor_backend_test` sale de ahí y agrega DTOs, bcrypt y parte del JWT, pero no compilaba y el ABM de usuarios fallaba al ejecutarse.

## Decisión

Continuar desde `refactor_backend_test`, en la rama `backend-modelo-y-login`.

## Alternativas

- Seguir desde `main`: compila con dos cambios, pero obliga a rehacer DTOs, cifrado y JWT.

## Consecuencias

- No se pierde nada de `main`, porque la rama lo contiene completo.
- El login pasa a ser conectar piezas existentes.
- El front de `main` deja de ser compatible con parte de la API hasta que se adapte.
