# ADR 0011: Importar encuestas por campaña

- **Estado:** Propuesto
- **Fecha:** 2026-12-28

## Contexto

Un archivo puede traer varios días: el de prueba tiene cuatro fechas. Importar por jornada obligaría a separarlo a mano.

## Decisión

- Importar los dos CSV (viviendas y personas) sobre una campaña.
- Asignar la jornada según la fecha de cada encuesta y la zona según sus coordenadas.
- Informar cuántas se importaron, cuántas estaban repetidas y cuáles no tienen jornada.

## Alternativas

- Importar por jornada: más simple de programar, más trabajo para quien la usa.

## Consecuencias

- Las jornadas tienen que existir antes de importar.
- Las encuestas sin coordenadas quedan sin zona. En el archivo de prueba son 6.
