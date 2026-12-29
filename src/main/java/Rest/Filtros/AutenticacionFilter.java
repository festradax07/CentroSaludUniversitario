package Rest.Filtros;

import Servicios.Implementacion.AuthService;
import Utils.Session.UsuarioActual;
import jakarta.annotation.Priority;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Controla el token y el rol en toda la API. Las anotaciones del método pisan a las de la clase:
 * PermitAll es público y RolesAllowed limita por rol. Sin anotación se rechaza, para que un
 * recurso nuevo nunca quede abierto por olvido.
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class AutenticacionFilter implements ContainerRequestFilter {

    private static final String BEARER = "Bearer ";

    @Context
    private ResourceInfo recurso;
    @Inject
    private AuthService authService;
    @Inject
    private UsuarioActual usuarioActual;

    @Override
    public void filter(ContainerRequestContext ctx) {
        // El navegador manda el preflight de CORS sin token.
        if (HttpMethod.OPTIONS.equals(ctx.getMethod())) return;

        Method metodo = recurso.getResourceMethod();
        if (metodo.isAnnotationPresent(PermitAll.class)) return;

        String cabecera = ctx.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (cabecera == null || !cabecera.startsWith(BEARER)) {
            throw new WebApplicationException("Hay que iniciar sesión", 401);
        }
        authService.autenticar(cabecera.substring(BEARER.length()));

        RolesAllowed permitidos = metodo.getAnnotation(RolesAllowed.class);
        if (permitidos == null) permitidos = recurso.getResourceClass().getAnnotation(RolesAllowed.class);
        if (permitidos == null || !Arrays.asList(permitidos.value()).contains(usuarioActual.getRol().name())) {
            throw new WebApplicationException("No tenés permiso para esta operación", 403);
        }
    }
}
