# ADR 0009: No borrar campañas ni jornadas con encuestas

- **Estado:** Implementado, a revisar por el equipo
- **Fecha:** 2026-12-28

## Contexto

Las jornadas se borran junto con su campaña, y las encuestas junto con su jornada. Un clic equivocado podía eliminar todo un relevamiento.

## Decisión

Si una campaña o jornada tiene encuestas, la API responde 409 y no borra nada.

## Alternativas

- Borrado en cascada: se pierden datos que no se pueden volver a relevar.
- Borrado lógico: útil, pero no lo pide el alcance.

## Consecuencias

- Para borrar una campaña con datos primero habría que quitar sus encuestas, y todavía no hay una operación para eso.
