package Rest;

import jakarta.annotation.security.RolesAllowed;
import Dtos.Jornada.DetailJornadaResponseDTO;
import Dtos.Jornada.JornadaRequestDTO;
import Servicios.Negocio.JornadaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;
import java.util.Map;

@Path("/jornadas")
@RequestScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Jornadas")
@RolesAllowed("ADMIN")
public class JornadaResource {

    @Inject
    private JornadaService service;

    @Context
    private UriInfo uriInfo;

    @GET
    @RolesAllowed({"ADMIN", "SALUD"})
    @Operation(summary = "Listar jornadas", description = "Con ?campania=ID devuelve solo las de esa campaña.")
    public List<DetailJornadaResponseDTO> listar(@QueryParam("campania") Long campaniaId) {
        return service.listar(campaniaId);
    }

    @GET
    @RolesAllowed({"ADMIN", "SALUD"})
    @Path("/{id}")
    @Operation(summary = "Obtener por ID")
    public DetailJornadaResponseDTO obtener(@PathParam("id") Long id) {
        return service.obtener(id);
    }

    @POST
    @Operation(summary = "Crear", description = "Devuelve 201 con Location; 400 si los datos no son válidos.")
    public Response crear(@NotNull @Valid JornadaRequestDTO dto) {
        Long id = service.crear(dto);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(String.valueOf(id)).build())
                .entity(Map.of("id", id)).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Actualizar")
    public Response actualizar(@PathParam("id") Long id, @NotNull @Valid JornadaRequestDTO dto) {
        service.actualizar(id, dto);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Eliminar", description = "409 si ya tiene encuestas cargadas.")
    public Response eliminar(@PathParam("id") Long id) {
        service.eliminar(id);
        return Response.noContent().build();
    }
}
