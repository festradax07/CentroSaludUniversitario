# ADR 0006: Mantener la herencia de Persona

- **Estado:** Aceptado
- **Fecha:** 2026-12-28

## Contexto

`Usuario` y `Encuestador` heredan de `Persona` con una tabla por clase (`JOINED`), pero ambos volvían a declarar el `@Id`. Además, una misma persona puede ser usuaria y encuestadora.

## Decisión

- Se mantiene la herencia, con `Persona` abstracta y un único `@Id`.
- El DNI es único dentro de cada tipo, no entre todas las personas. Lo valida el servicio.
- `EncuestaPersona` queda fuera de la jerarquía, porque la encuesta es anónima.

## Alternativas

- Una sola persona con varios roles: más flexible, pero cambia todo el modelo entregado.

## Consecuencias

- Quien sea usuario y encuestador se carga dos veces.
