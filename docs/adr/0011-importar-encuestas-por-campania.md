# ADR 0011: Importar encuestas por campaña

- **Estado:** Aceptado
- **Fecha:** 2026-12-28

## Contexto

Un archivo puede traer varios días: el de prueba tiene tres. Importar por jornada obligaría a separarlo a mano. Además, Epicollect exporta la hora en UTC: una encuesta hecha a las 21:01 figura con la fecha del día siguiente.

## Decisión

- Importar los dos CSV (viviendas y personas) sobre una campaña.
- Asignar la jornada según la fecha de cada encuesta, en hora argentina, y la zona según sus coordenadas.
- Si hay varias jornadas el mismo día, decide el horario. Si no alcanza para decidir, la encuesta no se importa y se informa.
- Rechazar el archivo si le falta alguna columna, en lugar de guardar datos vacíos.
- Informar cuántas se importaron, cuántas estaban repetidas y cuáles no tienen jornada.

## Alternativas

- Importar por jornada: más simple de programar, más trabajo para quien la usa.

## Consecuencias

- `POST /campanias/{id}/encuestas/importar` recibe los archivos `viviendas` y `personas`.
- Se puede repetir la importación: solo se agregan las encuestas que faltaban.
- Las jornadas tienen que existir antes de importar.
- Crear o modificar una zona después de importar no actualiza las encuestas ya cargadas. Falta resolverlo.
- Las encuestas sin coordenadas quedan sin zona. En el archivo de prueba son 6.
