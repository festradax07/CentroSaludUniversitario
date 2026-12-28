# ADR 0005: Modelo de campaña, jornada, zona y encuesta

- **Estado:** Aceptado
- **Fecha:** 2026-12-28

## Contexto

El alcance pide que una campaña ocurra en un barrio, tenga encuestadores y se componga de jornadas con fecha, encuestadores y zonas. También pide mapas agrupados por zona. El modelo no tenía zonas ni encuestadores en la jornada, ni forma de saber la zona de una encuesta.

## Decisión

- Campaña: un barrio, varios encuestadores (muchos a muchos) y sus jornadas.
- Jornada: varias zonas del barrio y varios encuestadores de la campaña.
- Encuesta: una jornada y, si se puede ubicar, una zona.
- Barrio suma ubicación e información de interés. Encuestador suma fecha de nacimiento, género y ocupación.
- Se quitan `activa` (se calcula con las fechas), `rutaArchivoEncuesta` y la entidad `Filtro` (guardar filtros es solo para grupos de 3).

```text
Barrio   1 --- N  Zona
Barrio   1 --- N  Campaña
Campaña  1 --- N  Jornada
Campaña  N --- M  Encuestador
Jornada  N --- M  Encuestador
Jornada  N --- M  Zona
Jornada  1 --- N  Encuesta
Zona  0..1 --- N  Encuesta
Encuesta 1 --- N  EncuestaPersona
```

## Alternativas

- Asignar una sola zona por jornada: el alcance habla de zonas, en plural.
- Calcular la zona de la encuesta en cada consulta: más lento y más complejo para el mapa.

## Consecuencias

- Se pueden agrupar casos por zona.
- Hay que recrear la base: Hibernate no borra las columnas viejas.
- El UML de la Entrega 2 quedó desactualizado.
- Faltan `Reporte`, `SolicitudReporte` y `DocumentoPublico`, que se agregan con sus pantallas.
