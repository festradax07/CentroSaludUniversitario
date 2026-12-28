package Rest;

import Dtos.Usuario.*;
import Servicios.Implementacion.AuthService;
import Servicios.Negocio.IUsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@Path("/auth")
@RequestScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADMIN", "SALUD", "REFERENTE", "VISITANTE"})
@Tag(name = "Sesión")
public class AuthResource {

    @Inject
    private AuthService authService;
    @Inject
    private IUsuarioService usuarioService;

    @POST
    @Path("/login")
    @PermitAll
    @Operation(summary = "Iniciar sesión", description = "Con email o nombre de usuario. 401 si los datos no coinciden, 403 si la cuenta no está habilitada.")
    public LoginResponse login(@NotNull @Valid LoginRequestDTO dto) {
        return authService.login(dto);
    }

    @POST
    @Path("/registro")
    @PermitAll
    @Operation(summary = "Registrarse", description = "La cuenta queda deshabilitada hasta que la apruebe un administrador.")
    public Response registrar(@NotNull @Valid RegistroRequestDTO dto) {
        usuarioService.registrar(dto);
        return Response.status(Response.Status.CREATED)
                .entity(Map.of("mensaje", "Registro recibido. Un administrador tiene que habilitar la cuenta.")).build();
    }

    @GET
    @Path("/yo")
    @Operation(summary = "Datos del usuario que inició sesión")
    public DetailUsuarioResponseDTO yo() {
        return authService.yo();
    }

    @PUT
    @Path("/password")
    @Operation(summary = "Cambiar la contraseña propia")
    public Response cambiarPassword(@NotNull @Valid PasswordChangeRequestDTO dto) {
        authService.cambiarPassword(dto);
        return Response.noContent().build();
    }
}
