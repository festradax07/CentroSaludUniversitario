# ADR 0004: DTOs con IDs para usuarios, campañas y jornadas

- **Estado:** Implementado, a revisar por el equipo
- **Fecha:** 2026-12-28

## Contexto

La API recibía y devolvía entidades. `Jornada.campania` tenía `@JsonbTransient` para evitar ciclos en el JSON, y por eso la campaña enviada se ignoraba: la jornada se guardaba sin vínculo. En usuarios había que ocultar la contraseña con un filtro.

## Decisión

Usuarios, campañas y jornadas usan DTOs. Las relaciones se envían como IDs (`campaniaId`, `zonaIds`, `encuestadorIds`) y el servicio busca las entidades y las valida.

## Alternativas

- Quitar `@JsonbTransient`: vuelven los ciclos al serializar.
- DTOs para todo: barrios, zonas, encuestadores y organizaciones son simples y siguen usando la entidad.

## Consecuencias

- El vínculo entre jornada y campaña se guarda.
- La contraseña no puede salir en una respuesta; se eliminó `OcultarPasswordFilter`.
- El front tiene que enviar IDs y leer los listados paginados desde `content`.
