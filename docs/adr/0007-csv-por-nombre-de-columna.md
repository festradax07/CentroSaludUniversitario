# ADR 0007: Leer el CSV por nombre de columna

- **Estado:** Implementado, a revisar por el equipo
- **Fecha:** 2026-12-28

## Contexto

Las clases mezclaban enlaces por posición y por nombre. En ese caso OpenCSV usa solo las posiciones y no avisa: las personas se leían sin edad, género, cobertura ni enfermedades. Además, "No sabe o no contesta" se convertía en "no".

## Decisión

- Todas las columnas se enlazan por nombre, con `@CsvBindByName` o `@CsvCustomBindByName`.
- `LectorCSV` saltea el BOM, que si no queda pegado al nombre de la primera columna.
- En las preguntas de sí o no, "No sabe o no contesta" se guarda como `null`.

## Alternativas

- Todo por posición: se rompe si el formulario suma una pregunta.

## Consecuencias

- Con los archivos de prueba se leen 72 encuestas y 131 personas con sus datos.
- Las viviendas sin agua potable pasan de 24 a 14: las otras 10 no sabían o no contestaron.
- Si cambia el nombre de una columna del formulario, hay que actualizar la anotación.
