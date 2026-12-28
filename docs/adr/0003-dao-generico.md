# ADR 0003: DAO genérico para las operaciones comunes

- **Estado:** Implementado, a revisar por el equipo
- **Fecha:** 2026-12-28

## Contexto

Los ocho DAOs repetían alta, baja, modificación y búsqueda. Había diferencias por error: seis `existsById` devolvían siempre `false`, y borrar una zona no abría transacción.

## Decisión

`Persistencia/GenericDaoImpl` implementa las operaciones comunes. Cada DAO hereda de él y agrega solo sus consultas propias.

## Alternativas

- Corregir cada DAO por separado: deja la repetición que causó los errores.

## Consecuencias

- Un arreglo en las operaciones comunes vale para todas las entidades.
- Sigue el patrón DAO con JPA que pide la cátedra.
