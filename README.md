# Centro de Salud Universitario

Sistema para cargar y consultar las encuestas de salud que se hacen en los barrios. Trabajo Final de Java y Aplicaciones Avanzadas sobre Internet (UNLP, 2025).

- **API:** Jakarta EE sobre Tomcat 10.1, con Jersey, CDI (Weld) y JPA (Hibernate).
- **Base:** MySQL 8.4.
- **Front:** Angular 20 con Angular Material, en `front-end-csu/`.

## Levantar todo

Solo hace falta Docker con Compose.

1. Copiar la configuración y completar los valores vacíos de `.env`:

   ```bash
   cp .env.ejemplo .env
   ```

2. Construir y levantar. La primera vez descarga las imágenes y las dependencias:

   ```bash
   docker compose up -d --build --wait
   ```

3. Entrar a <http://localhost:8088> con el usuario `admin` y la contraseña puesta en `ADMIN_PASSWORD`.

La documentación de la API está en <http://localhost:8088/csu/swagger-ui/>.

La aplicación solo se puede abrir desde la misma máquina. Antes de publicarla en una red hay que ponerle HTTPS, porque las contraseñas viajan en cada ingreso.

## Primeros pasos en la aplicación

1. Crear el barrio y sus zonas.
2. Crear los encuestadores y, si corresponde, la organización social.
3. Crear la campaña y, desde su detalle, las jornadas.
4. Importar los dos CSV de Epicollect desde el detalle de la campaña. Si falta alguna jornada, la pantalla dice de qué fecha.
5. Para ver el mapa, los gráficos y la tabla, ingresar con un usuario del perfil Personal de Salud. El administrador no accede a esos datos.

## Comandos útiles

| Para | Comando |
|---|---|
| Ver los mensajes de la aplicación | `docker compose logs -f app` |
| Aplicar cambios del código | `docker compose up -d --build --wait` |
| Apagar, conservando los datos | `docker compose down` |
| **Borrar también todos los datos** | `docker compose down -v` |

Copia de seguridad de la base:

```bash
docker compose exec -T db sh -c 'exec mysqldump --no-tablespaces -ucsu_dba -p"$MYSQL_PASSWORD" csu_app' > copia.sql
```

La copia tiene datos personales y de salud: no hay que subirla al repositorio.

## Desarrollo

**Front con recarga automática.** Con la aplicación levantada, desde `front-end-csu/`, y abriendo <http://localhost:4200>:

```bash
docker run --rm -it -u $(id -u):$(id -g) -e HOME=/tmp -e NG_CLI_ANALYTICS=false \
  -v "$PWD":/app -w /app -p 127.0.0.1:4200:4200 node:22 \
  sh -c 'npm ci && npx ng serve --host 0.0.0.0'
```

Usa la API de `http://localhost:8088`. Si corre en otro puerto, se cambia en `front-end-csu/src/environments/environment.development.ts`.

**API sin Docker.** Requiere JDK 21, Maven, Tomcat 10.1 y MySQL. Crear la base con `create_database.sql`, compilar con `mvn clean package` y copiar `target/csu-1.0-SNAPSHOT.war` a `webapps/csu.war`. Tomcat necesita las variables `JWT_SECRET` y `ADMIN_PASSWORD`; `DB_URL`, `DB_USER` y `DB_PASSWORD` son opcionales y reemplazan lo que dice `persistence.xml`.

Las tablas las crea Hibernate al arrancar. `create_tables.sql` es de una versión anterior y no se usa.

## Documentación

- [Bitácora](docs/bitacora.md): qué se hizo, qué se descubrió y qué falta.
- [Decisiones](docs/adr/README.md): el porqué de cada una.
