package Dtos.Encuesta;

import Utils.Enums.Enfermedad;
import Utils.Enums.Genero;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.ws.rs.QueryParam;

import java.time.LocalDate;

/**
 * Filtros de la consulta de encuestas. Los de vivienda se aplican a la encuesta; los de persona
 * los tiene que cumplir todos una misma persona ("diabetes sin cobertura" no mezcla a dos convivientes).
 */
public class FiltroEncuestas {

    /** CON: obra social, prepaga o PAMI. SIN: solo el sistema público. */
    public enum Cobertura { CON, SIN }

    @QueryParam("campania") public Long campania;
    @QueryParam("barrio") public Long barrio;
    @QueryParam("zona") public Long zona;
    @Parameter(description = "Fecha de la jornada, yyyy-MM-dd")
    @QueryParam("desde") public LocalDate desde;
    @QueryParam("hasta") public LocalDate hasta;
    @QueryParam("aguaPotable") public Boolean aguaPotable;

    @QueryParam("edadMin") public Integer edadMin;
    @QueryParam("edadMax") public Integer edadMax;
    @QueryParam("genero") public Genero genero;
    @QueryParam("cobertura") public Cobertura cobertura;
    @QueryParam("enfermedad") public Enfermedad enfermedad;
}
