# Decisiones de arquitectura (ADR)

Cada archivo explica una decisión: qué problema había, qué se eligió, qué se descartó y qué implica.

| ADR | Decisión | Estado |
|---|---|---|
| [0001](0001-seguir-desde-la-rama-de-refactor.md) | Seguir desde la rama de refactor | Aceptado |
| [0002](0002-transacciones-en-los-servicios.md) | Transacciones en los servicios y un EntityManager por request | Implementado, a revisar por el equipo |
| [0003](0003-dao-generico.md) | DAO genérico para las operaciones comunes | Implementado, a revisar por el equipo |
| [0004](0004-dtos-en-la-api.md) | DTOs con IDs para usuarios, campañas y jornadas | Implementado, a revisar por el equipo |
| [0005](0005-modelo-de-campania-y-jornada.md) | Modelo de campaña, jornada, zona y encuesta | Aceptado |
| [0006](0006-herencia-de-persona.md) | Mantener la herencia de Persona | Aceptado |
| [0007](0007-csv-por-nombre-de-columna.md) | Leer el CSV por nombre de columna | Implementado, a revisar por el equipo |
| [0008](0008-errores-en-json.md) | Errores de la API en JSON | Implementado, a revisar por el equipo |
| [0009](0009-no-borrar-campanias-con-encuestas.md) | No borrar campañas ni jornadas con encuestas | Implementado, a revisar por el equipo |
| [0010](0010-rol-referente.md) | Rol Referente vinculado a una organización | Aceptado |
| [0011](0011-importar-encuestas-por-campania.md) | Importar encuestas por campaña | Aceptado |
| [0012](0012-login-con-jwt.md) | Login con JWT y permisos por rol | Aceptado |
| [0013](0013-datos-personales-de-las-encuestas.md) | Sacar del repositorio los datos personales de las encuestas | Propuesto |
| [0014](0014-front-y-api-en-el-mismo-tomcat.md) | Front y API en el mismo Tomcat | Implementado, a revisar por el equipo |
| [0015](0015-consulta-de-encuestas-y-mapa.md) | Consulta de encuestas y mapa con posiciones aproximadas | Aceptado; falta revisar el acceso |

## Estados

- **Propuesto:** todavía no se decidió ni se implementó.
- **Implementado, a revisar por el equipo:** ya está en el código, pero falta que el equipo lo confirme.
- **Aceptado:** confirmado.
- **Reemplazado:** otra decisión ocupa su lugar; se indica cuál.

## Cómo agregar una

1. Copiar [plantilla.md](plantilla.md) con el número siguiente y un nombre corto.
2. Sumarla a la tabla.
3. Si cambia una decisión ya aceptada, crear una nueva y marcar la anterior como reemplazada.
