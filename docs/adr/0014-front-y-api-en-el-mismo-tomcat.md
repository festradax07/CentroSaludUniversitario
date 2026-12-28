# ADR 0014: Front y API en el mismo Tomcat

- **Estado:** Implementado, a revisar por el equipo
- **Fecha:** 2026-12-28

## Contexto

Hacía falta levantar la base, la API y el front con un solo comando, sin instalar Java, Maven ni Node.

## Decisión

- `docker-compose.yml` levanta dos contenedores: MySQL y Tomcat.
- El `Dockerfile` compila la API y el front. Tomcat sirve el front en `/` y la API en `/csu/api`.
- Las rutas del front que no son archivos devuelven `index.html`, con el `RewriteValve` de Tomcat.
- Las claves van en `.env`, que no se versiona. Si falta alguna, Compose no arranca y dice cuál.
- Los puertos solo quedan abiertos para la misma máquina.
- Los CSV de encuestas se excluyen de la imagen porque tienen datos personales.

## Alternativas

- Nginx aparte para el front: es más común en producción, pero suma otro contenedor y otra configuración.

## Consecuencias

- Front y API comparten origen, así que CORS solo se usa al desarrollar con `ng serve`.
- Un cambio en el front obliga a reconstruir la imagen y reiniciar la API.
- Un archivo inexistente también devuelve `index.html` con código 200, en lugar de 404.
