package Rest;

import jakarta.annotation.security.RolesAllowed;
import Dtos.Campania.DetailCampaniaResponseDTO;
import Dtos.Campania.ListCampaniaResponseDTO;
import Dtos.Usuario.PageResponse;
import Dtos.Campania.CampaniaRequestDTO;
import Dtos.Encuesta.ResultadoImportacionDTO;
import Servicios.Implementacion.CampaniaService;
import Servicios.Implementacion.ImportacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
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

import org.glassfish.jersey.media.multipart.FormDataParam;

import java.io.InputStream;
import java.util.Map;

@Path("/campanias")
@RequestScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Campañas")
@RolesAllowed("ADMIN")
public class CampaniaResource {

    @Inject
    private CampaniaService service;

    @Inject
    private ImportacionService importacionService;

    @Context
    private UriInfo uriInfo;

    @GET
    @RolesAllowed({"ADMIN", "SALUD"})
    @Operation(summary = "Listar campañas (paginado)")
    public PageResponse<ListCampaniaResponseDTO> listar(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") @DefaultValue("") String sort,
            @QueryParam("q") String q) {
        return service.listar(page, size, sort, q);
    }

    @GET
    @RolesAllowed({"ADMIN", "SALUD"})
    @Path("/{id}")
    @Operation(summary = "Obtener por ID")
    public DetailCampaniaResponseDTO obtener(@PathParam("id") Long id) {
        return service.obtener(id);
    }

    @POST
    @Operation(summary = "Crear", description = "Devuelve 201 con Location; 400 si los datos no son válidos.")
    public Response crear(@NotNull @Valid CampaniaRequestDTO dto) {
        Long id = service.crear(dto);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(String.valueOf(id)).build())
                .entity(Map.of("id", id)).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Actualizar")
    public Response actualizar(@PathParam("id") Long id, @NotNull @Valid CampaniaRequestDTO dto) {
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

    @POST
    @Path("/{id}/encuestas/importar")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Operation(summary = "Importar encuestas desde los CSV de Epicollect",
            description = "Asigna cada encuesta a la jornada de su fecha y a la zona de sus coordenadas. "
                    + "Se puede repetir: las encuestas ya cargadas se saltean.")
    public ResultadoImportacionDTO importar(@PathParam("id") Long id,
                                            @Parameter(schema = @Schema(type = "string", format = "binary"))
                                            @FormDataParam("viviendas") InputStream viviendas,
                                            @Parameter(schema = @Schema(type = "string", format = "binary"))
                                            @FormDataParam("personas") InputStream personas) {
        if (viviendas == null || personas == null) {
            throw new BadRequestException("Hay que enviar los dos archivos: viviendas y personas");
        }
        return importacionService.importar(id, viviendas, personas);
    }
}
