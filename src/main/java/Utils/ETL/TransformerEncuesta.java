package Utils.ETL;

import Modelo.Encuesta;
import Modelo.EncuestaPersona;

import java.util.List;
import java.util.Map;

/** Descarta las entrevistas no realizadas y une cada vivienda con sus personas. */
public class TransformerEncuesta implements Transformer<List<Encuesta>, List<Encuesta>> {

    private final Map<String, List<EncuestaPersona>> personasPorUuid;

    public TransformerEncuesta(List<EncuestaPersona> personas) {
        this.personasPorUuid = new TransformerEncuestaPersonas().transform(personas);
    }

    @Override
    public List<Encuesta> transform(List<Encuesta> input) {
        List<Encuesta> validas = input.stream()
                // Sin tipo de vivienda no hubo entrevista: nadie en la casa, menores o no quisieron responder.
                .filter(e -> e.getTipoVivienda() != null && e.getUuidApi() != null && e.getFechaCreacion() != null)
                .toList();
        validas.forEach(e -> e.setPersonas(personasPorUuid.getOrDefault(e.getUuidApi(), List.of())));
        return validas;
    }
}
