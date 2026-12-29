# ADR 0013: Sacar del repositorio los datos personales de las encuestas

- **Estado:** Propuesto
- **Fecha:** 2026-12-28

## Contexto

Los CSV de prueba versionados contienen datos personales y de salud, y el formulario promete anonimato.

## Decisión

- No importar columnas que identifiquen a las personas.
- Reemplazar los CSV por una versión anonimizada.
- Quitar los originales también del historial de Git.

## Alternativas

- Borrarlos solo de la última versión: siguen disponibles en el historial.

## Consecuencias

- Reescribir el historial obliga a los dos integrantes a volver a clonar el repositorio.
- La importación actual ya ignora nombre, dirección y contacto, pero sí guarda las coordenadas de la vivienda.
