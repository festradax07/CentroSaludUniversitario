# ADR 0012: Login con JWT y permisos por rol

- **Estado:** Aceptado
- **Fecha:** 2026-12-28

## Contexto

La API no pedía credenciales. La rama de refactor ya incluía `JwtService` y el cifrado de contraseñas, sin usar.

## Decisión

- `POST /auth/login` entrega un token y `POST /auth/registro` crea un usuario deshabilitado.
- Un filtro de Jersey rechaza todo lo que no esté permitido con `@PermitAll` o `@RolesAllowed`. Un recurso nuevo sin anotar queda cerrado.
- El token solo identifica al usuario. El rol y si está habilitado se consultan en la base **en cada pedido**, así que deshabilitar a alguien o cambiarle el rol tiene efecto en el momento.
- El token vale 8 horas y no se renueva.
- El front guarda el token en `localStorage` y lo envía con un interceptor. Los guards de las rutas son solo comodidad: los permisos los controla la API.
- El primer administrador se crea al arrancar, si no hay ninguno, con la clave de `ADMIN_PASSWORD`.

| Variable | Uso | Por defecto |
|---|---|---|
| `JWT_SECRET` | Firma los tokens; 32 caracteres o más | Obligatoria: sin ella nadie puede ingresar |
| `JWT_ACCESS_MINUTES` | Duración del token | 480 |
| `ADMIN_PASSWORD` | Contraseña del primer administrador; 8 caracteres o más | Sin ella no se crea |
| `ADMIN_USERNAME`, `ADMIN_EMAIL` | Datos del primer administrador | `admin`, `admin@csu.local` |

## Alternativas

- Sesión en el servidor: también válida, pero requiere cookies entre dos orígenes distintos (front y API).
- Confiar en el token sin consultar la base: ahorra una consulta por pedido, pero un usuario deshabilitado seguiría entrando hasta que venza.

## Consecuencias

- Cada pedido suma una consulta a la base.
- Cerrar sesión o cambiar la contraseña no anula los tokens ya emitidos: valen hasta que vencen.
- Un script inyectado en la página podría leer el token de `localStorage`.
- No hay límite de intentos de ingreso.
