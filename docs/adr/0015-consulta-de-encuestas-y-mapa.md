# ADR 0015: Consulta de encuestas y mapa con posiciones aproximadas

- **Estado:** Aceptado; falta que el equipo revise quién tiene acceso
- **Fecha:** 2026-12-29

## Contexto

El Personal de Salud necesita mapa, gráficos y tabla con filtros. Las coordenadas de una encuesta señalan una vivienda con datos de salud, y el formulario promete anonimato.

## Decisión

- Tres consultas con los mismos filtros: `GET /encuestas/personas`, `/encuestas/mapa` y `/encuestas/estadisticas`.
- **Posiciones aproximadas:** la API agrupa las viviendas en cuadros de 0,001 grados, cerca de una manzana. Las coordenadas exactas nunca llegan al navegador, y la tabla no trae nada que ubique la vivienda.
- **Acceso:** solo el rol Salud. El Administrador importa las encuestas, pero no las consulta.
- Los filtros de persona los tiene que cumplir todos una misma persona: "diabetes sin cobertura" no mezcla a dos convivientes.
- "Sin cobertura" es quien usa solo el sistema público. Quien no contestó no se cuenta.
- El mapa usa Leaflet con OpenStreetMap, que no pide clave ni cuenta. Los gráficos son HTML, sin otra librería.

## Alternativas

- Mapa de calor difuminado: disimula mejor los cuadros, pero no permite leer cuántas viviendas hay.
- Ocultar los cuadros con pocas viviendas: protege más, pero con 72 encuestas dejaría casi vacío el mapa filtrado.

## Consecuencias

- Con filtros muy específicos puede quedar una sola vivienda en un cuadro. Alguien que conozca la manzana podría deducir quién es.
- El navegador pide las imágenes del mapa a OpenStreetMap, que ve qué área se consulta pero no los datos. Sin internet, los cuadros se ven sin mapa de fondo.
