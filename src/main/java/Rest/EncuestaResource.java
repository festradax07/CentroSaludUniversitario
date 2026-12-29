package Rest;

import Dtos.Encuesta.EstadisticasDTO;
import Dtos.Encuesta.FiltroEncuestas;
import Dtos.Encuesta.MapaEncuestasDTO;
import Dtos.Encuesta.PersonaEncuestadaDTO;
import Dtos.Usuario.PageResponse;
import Servicios.Implementacion.ConsultaEncuestasService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

/** Son datos de salud: solo los consulta el Personal de Salud, no el Administrador. */
@Path("/encuestas")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Encuestas", description = "Consulta para el Personal de Salud")
@RolesAllowed("SALUD")
public class EncuestaResource {

    @Inject
    private ConsultaEncuestasService service;

    @GET
    @Path("/personas")
    @Operation(summary = "Tabla de personas encuestadas", description = "Paginada y sin datos que ubiquen la vivienda.")
    public PageResponse<PersonaEncuestadaDTO> personas(@BeanParam FiltroEncuestas filtro,
                                                       @QueryParam("page") @DefaultValue("0") int page,
                                                       @QueryParam("size") @DefaultValue("20") int size) {
        return service.personas(filtro, page, size);
    }

    @GET
    @Path("/mapa")
    @Operation(summary = "Viviendas por celda", description = "Posiciones aproximadas, en celdas de una manzana.")
    public MapaEncuestasDTO mapa(@BeanParam FiltroEncuestas filtro) {
        return service.mapa(filtro);
    }

    @GET
    @Path("/estadisticas")
    @Operation(summary = "Conteos para los gráficos")
    public EstadisticasDTO estadisticas(@BeanParam FiltroEncuestas filtro) {
        return service.estadisticas(filtro);
    }
}
