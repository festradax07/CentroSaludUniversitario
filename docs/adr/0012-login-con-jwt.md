# ADR 0012: Login con JWT y permisos por rol

- **Estado:** Propuesto
- **Fecha:** 2026-12-28

## Contexto

La API no pide credenciales. La rama de refactor ya incluye `JwtService` y el cifrado de contraseñas, sin usar.

## Decisión

- `POST /auth/login` entrega un token y `POST /auth/registro` crea un usuario deshabilitado.
- Un filtro de Jersey valida el token y el rol en cada recurso.
- La clave se lee de la variable de entorno `JWT_SECRET`.

## Alternativas

- Sesión en el servidor: también válida, pero requiere cookies entre dos orígenes distintos (front y API).

## Consecuencias

- El front necesita un interceptor que envíe el token.
- Deshabilitar a un usuario no invalida su token hasta que venza, salvo que el filtro consulte la base.
