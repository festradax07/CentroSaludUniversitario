# ADR 0002: Transacciones en los servicios y un EntityManager por request

- **Estado:** Implementado, a revisar por el equipo
- **Fecha:** 2026-12-28

## Contexto

Cada DAO abría y cerraba su propia transacción, así que una operación con varios DAOs podía quedar a medias. En usuarios se usaba `@Transactional`, pero Tomcat no incluye JTA y nadie lo ejecutaba: el alta no guardaba nada. Además, cada DAO recibía un `EntityManager` distinto que nunca se cerraba. La Entrega 4 pide `@RequestScoped`.

## Decisión

- `Utils/Resources` produce un `EntityManager` `@RequestScoped` y lo cierra con `@Disposes`.
- `Utils/TransactionalInterceptor` ejecuta `@Transactional` sobre la transacción local.
- Los servicios llevan `@Transactional`. Los DAOs no abren transacciones.

## Alternativas

- Transacciones a mano en cada servicio: mucho código repetido y fácil de olvidar.
- Agregar un gestor JTA: demasiado para una sola base de datos.

## Consecuencias

- Cada llamada a un servicio se guarda completa o no se guarda.
- Todo servicio nuevo que escriba necesita `@Transactional`; sin eso, los cambios no se guardan.
