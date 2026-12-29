# ADR 0010: Rol Referente vinculado a una organización

- **Estado:** Aceptado
- **Fecha:** 2026-12-28

## Contexto

El alcance define cuatro perfiles, pero el sistema no tenía el de Referente de Organización Social. Los reportes se comparten con referentes específicos.

## Decisión

Se agrega el rol `REFERENTE`. Un usuario con ese rol debe tener una organización social; los demás no llevan ninguna.

## Alternativas

- Una clase `Referente` aparte: complica el login y el cambio de rol por un solo dato.

## Consecuencias

- Una organización puede tener varios referentes.
- Hay que crear la organización antes que su referente.
