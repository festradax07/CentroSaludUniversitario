# Bitácora

Registro de lo que se descubre y lo que se implementa, con lo más nuevo arriba. El porqué de cada decisión está en los [ADR](adr/README.md).

## Estado actual

| Área | Estado | Falta |
|---|---|---|
| ABM en la API | Funciona | `Location` en las altas de barrios, zonas, encuestadores y organizaciones |
| Campaña, jornada y encuesta vinculadas | Funciona | |
| Importación del CSV | Funciona | Actualizar la zona de las encuestas si cambian las zonas ([ADR 0011](adr/0011-importar-encuestas-por-campania.md)) |
| Login, permisos y registro | Funciona | Límite de intentos y pantalla para cambiar la contraseña ([ADR 0012](adr/0012-login-con-jwt.md)) |
| Front del Administrador | Funciona | Dibujar las zonas en un mapa: hoy se escriben las coordenadas |
| Front del Personal de Salud | Parcial | Solo ve campañas y jornadas |
| Mapa, tablas, gráficos y reportes | Pendiente | Todo |
| Referente y Visitante | Pendiente | Solo existe el rol Referente |
| README y Docker | Funciona | HTTPS para usarlo desde otras máquinas ([ADR 0014](adr/0014-front-y-api-en-el-mismo-tomcat.md)) |
| Servlet de pruebas | Pendiente | Todo |
| Pruebas automáticas | Parcial | Hay dos archivos de pruebas del front, sin ejecutar; el backend no tiene |

## 2026-12-28: README y Docker

- La base, la API y el front se levantan con `docker compose up -d --build --wait` ([README](../README.md), [ADR 0014](adr/0014-front-y-api-en-el-mismo-tomcat.md)).
- El usuario y la contraseña de la base se pueden cambiar con `DB_USER` y `DB_PASSWORD`.
- `ng serve` ahora usa la API del puerto 8088, el de Docker; antes usaba el 8080.

**Descubrimiento:** en el `RewriteValve` de Tomcat, la condición `-f` necesita `REQUEST_PATH`. Con `REQUEST_FILENAME`, los `.js` también devolvían `index.html` y la pantalla quedaba en blanco.

**Cómo se verificó:** desde una base vacía, con el mismo recorrido en Firefox de la entrada anterior. Los datos siguen después de `down` y `up`, y la imagen no contiene los CSV.

**Próximo paso:** tabla filtrada, mapa y gráficos para Personal de Salud.

## 2026-12-28: login y front nuevo

### Qué se implementó

- API: ingreso, registro, cambio de contraseña y permisos por rol en todos los recursos ([ADR 0012](adr/0012-login-con-jwt.md)).
- Front: ingreso, registro, menú según el rol y pantallas de usuarios, barrios con zonas, organizaciones, encuestadores, campañas con sus jornadas e importación de encuestas.
- Las pantallas viejas se reescribieron en lugar de adaptarse: esperaban otro formato de la API y repetían el formulario en el alta y la edición.
- La carpeta `campañas` pasó a llamarse `campanias`.

### Descubrimientos

| Qué se encontró | Qué se hizo | ADR |
|---|---|---|
| `ng build` fallaba porque intentaba generar de antemano las rutas con ID | Todo se dibuja en el navegador | |
| Las campañas nuevas se guardaban siempre con la organización 1, escrita en el código | Se elige en el formulario | |
| Las jornadas no tenían dónde elegir la campaña | Se cargan desde el detalle de la campaña | [0005](adr/0005-modelo-de-campania-y-jornada.md) |
| Un administrador podía deshabilitarse a sí mismo y dejar el sistema sin acceso | La API lo rechaza con 409 | [0012](adr/0012-login-con-jwt.md) |

### Cómo se verificó

Con el WAR en Tomcat, una base MySQL temporal y el front compilado, usado desde Firefox:

- sin token, con el token alterado o sin firma: 401; con un rol que no corresponde: 403;
- un usuario deshabilitado con la sesión abierta vuelve al ingreso en su siguiente pedido;
- recorrido completo del administrador, desde crear el barrio hasta importar los CSV reales: 72 encuestas y 131 personas;
- sin jornadas cargadas, la importación informa qué días faltan;
- Personal de Salud ve las campañas sin las acciones de administración.

Las pruebas unitarias del front compilan, pero no se ejecutaron porque necesitan Chrome.

## 2026-12-28: importación de encuestas

### Descubrimientos

| Qué se encontró | Qué se hizo | ADR |
|---|---|---|
| Epicollect exporta la hora en UTC: una encuesta del 10 de mayo a las 21:01 figuraba el 11 | La jornada se busca en hora argentina | [0011](adr/0011-importar-encuestas-por-campania.md) |
| Si falta una columna, OpenCSV deja el dato vacío sin avisar | El archivo se rechaza y se informa qué columnas faltan | [0011](adr/0011-importar-encuestas-por-campania.md) |
| La aplicación no arrancó una vez: Weld no encontró clases del proyecto | **Sin resolver.** No se repitió en 3 arranques seguidos ni en otros 12 con el mismo WAR. Si vuelve a pasar, reiniciar Tomcat y guardar el log | |

### Cómo se verificó

Con los CSV reales sobre una base temporal, y comparado con un cálculo aparte en Python:

- 75 filas leídas: 72 importadas con 131 personas y 3 entrevistas no realizadas;
- encuestas por jornada: 63, 6, 2 y 1; por zona de prueba: 40, 26 y 6 sin coordenadas;
- repetir la importación no duplica datos;
- archivos invertidos, columnas faltantes, valores desconocidos y archivos ausentes devuelven 400.

### Próximos pasos

1. Login, permisos y registro ([ADR 0012](adr/0012-login-con-jwt.md)).
2. Adaptar el front.

## 2026-12-28: revisión general y arreglo del backend

Rama `backend-modelo-y-login`, commit `b3bd27a`.

### Descubrimientos

| Qué se encontró | Qué se hizo | ADR |
|---|---|---|
| Ni `main` ni la rama de refactor compilaban con Java 21 | Corregido; se sigue desde la rama de refactor | [0001](adr/0001-seguir-desde-la-rama-de-refactor.md) |
| El alta de usuarios de la rama de refactor no guardaba nada | Transacciones en los servicios | [0002](adr/0002-transacciones-en-los-servicios.md) |
| Los DAOs repetían código, con errores distintos en cada uno | DAO genérico | [0003](adr/0003-dao-generico.md) |
| La jornada se guardaba sin su campaña, y editarla borraba el vínculo | DTOs con IDs | [0004](adr/0004-dtos-en-la-api.md) |
| El modelo no permitía cumplir parte del alcance, como agrupar por zona | Modelo corregido | [0005](adr/0005-modelo-de-campania-y-jornada.md), [0006](adr/0006-herencia-de-persona.md), [0010](adr/0010-rol-referente.md) |
| Las 131 personas del CSV se leían sin edad, género, cobertura ni enfermedades | Lectura por nombre de columna | [0007](adr/0007-csv-por-nombre-de-columna.md) |
| "No sabe" contaba como "no": 24 viviendas sin agua potable en lugar de 14 | Se guarda como dato vacío | [0007](adr/0007-csv-por-nombre-de-columna.md) |
| Datos repetidos o inválidos daban error 500 en HTML | Errores en JSON con su código | [0008](adr/0008-errores-en-json.md) |
| Borrar una campaña podía eliminar todas sus encuestas | Se rechaza con 409 | [0009](adr/0009-no-borrar-campanias-con-encuestas.md) |
| Swagger no mostraba la API por una dependencia vieja (`javax`) | Dependencia eliminada | |
| Los CSV versionados tienen datos personales | **Pendiente** | [0013](adr/0013-datos-personales-de-las-encuestas.md) |
| En el front, encuestadores apunta a una URL sin `/csu` y `ng build` falla | **Pendiente** | |

### Cómo se verificó

Con MySQL 8.4 y Tomcat 10.1 en contenedores temporales:

- altas, listados, ediciones y bajas por la API, incluidos los errores esperados;
- lectura de los CSV y guardado de 72 encuestas y 131 personas, todas vinculadas. Las otras 3 filas son entrevistas no realizadas.

No hay pruebas automáticas todavía. El front no se probó contra la API nueva.

### Para tener en cuenta

- Hay que recrear la base `csu_app` antes de usar esta rama.
- `DB_URL` permite usar otra base sin cambiar `persistence.xml`.
- `create_tables.sql` quedó obsoleto: las tablas las crea Hibernate.

### Próximos pasos

1. Importación del CSV.
2. Login, permisos y registro.
3. Adaptar el front.

## Antes de esta bitácora

Reconstruido a partir del historial de Git.

| Período | Avance |
|---|---|
| Junio de 2025 | Entidades, conexión con la base, DAOs y servicios |
| 2 de julio de 2025 | Entrega 3: persistencia y lectura del CSV |
| 3 al 16 de julio de 2025 | API REST con CDI, Swagger e inicio del front en Angular |
| 17 al 27 de julio de 2025 | Mejoras del front; queda sin resolver el vínculo entre campaña, jornada y encuesta |
| Agosto y septiembre de 2025 | Rama de refactor: DTOs, cifrado de contraseñas y JWT, sin terminar |

## Cómo mantenerla

- Una sección por fecha de trabajo, con descubrimientos, verificación y próximos pasos.
- Actualizar también la tabla de estado actual.
- Anotar lo que quedó sin probar o pendiente, no solo lo terminado.
- Si hubo que elegir entre opciones, escribir un ADR y enlazarlo.
